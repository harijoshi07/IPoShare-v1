package com.example.iposhare_v1.ui.results

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject

internal fun captchaScript(
    captchaIdentifier: String,
    symbol: String,
    companyName: String,
    category: String,
): String =
    """
        (function() {
          function fetchWithTimeout(url, options) {
            var controller = new AbortController();
            var timer = setTimeout(function() { controller.abort(); }, 20000);
            options.signal = controller.signal;
            return fetch(url, options).finally(function() { clearTimeout(timer); });
          }

          function normalize(value) {
            return (value || '')
              .toLowerCase()
              .replace(/\([^)]*\)/g, ' ')
              .replace(/limited/g, ' ')
              .replace(/ltd\./g, ' ')
              .replace(/ltd/g, ' ')
              .replace(/[^a-z0-9]+/g, ' ')
              .trim();
          }

          function preferredShare(matches) {
            var normalizedCategory = ${category.jsQuoted()}.toLowerCase();
            var wantsGeneral = normalizedCategory.indexOf('foreign') === -1 &&
              normalizedCategory.indexOf('local') === -1;
            return matches.find(function(share) {
              var name = (share.name || '').toLowerCase();
              if (normalizedCategory.indexOf('foreign') !== -1) {
                return name.indexOf('foreign') !== -1;
              }
              if (normalizedCategory.indexOf('local') !== -1) {
                return name.indexOf('local') !== -1;
              }
              return wantsGeneral && name.indexOf('general public') !== -1;
            }) || matches[0];
          }

          function resolveCompanyShare() {
            return fetchWithTimeout('/result/companyShares/fileUploaded', {
              method: 'GET',
              credentials: 'include',
              headers: {
                'Accept': 'application/json, text/plain, */*',
                'Cache-Control': 'no-cache',
                'Pragma': 'no-cache'
              }
            }).then(function(response) {
              return response.text().then(function(body) {
                var parsed = JSON.parse(body);
                var shares = (parsed.body && parsed.body.companyShareList) || [];
                var symbolMatches = shares.filter(function(share) {
                  return share.isFileUploaded &&
                    (share.scrip || '').toLowerCase() === ${symbol.jsQuoted()}.toLowerCase();
                });
                var matches = symbolMatches.length > 0 ? symbolMatches : shares.filter(function(share) {
                  return share.isFileUploaded &&
                    normalize(share.name).indexOf(normalize(${companyName.jsQuoted()})) !== -1;
                });
                var selected = preferredShare(matches);
                if (!selected) {
                  throw new Error('CDSC_COMPANY_MATCH');
                }
                return selected;
              });
            });
          }

          resolveCompanyShare().then(function(companyShare) {
            return fetchWithTimeout('/result/captcha/reload/' + ${captchaIdentifier.jsQuoted()}, {
              method: 'POST',
              credentials: 'include',
              headers: {
                'Accept': 'application/json, text/plain, */*',
                'Cache-Control': 'no-cache',
                'Pragma': 'no-cache',
                'X-Security-Request': 'required'
              }
            }).then(function(response) {
              return response.text().then(function(body) {
                IpoResultBridge.onCaptcha(JSON.stringify({
                  status: response.status,
                  ok: response.ok,
                  contentType: response.headers.get('content-type') || '',
                  companyShareId: companyShare.id,
                  companyShareName: companyShare.name || '',
                  body: body
                }));
              });
            });
          }).catch(function(error) {
            IpoResultBridge.onError(
              error.message === 'CDSC_COMPANY_MATCH'
                ? 'CDSC_COMPANY_MATCH'
                : error.name === 'AbortError'
                  ? 'CDSC_TIMEOUT'
                  : error.name === 'SyntaxError'
                    ? 'CDSC_MALFORMED_RESPONSE'
                    : 'CDSC_UNAVAILABLE'
            );
          });
        })();
    """.trimIndent()

internal fun resultScript(
    companyShareId: Long,
    boid: String,
    captcha: String,
    captchaIdentifier: String,
): String =
    """
        (function() {
          function fetchWithTimeout(url, options) {
            var controller = new AbortController();
            var timer = setTimeout(function() { controller.abort(); }, 20000);
            options.signal = controller.signal;
            return fetch(url, options).finally(function() { clearTimeout(timer); });
          }

          fetchWithTimeout('/result/result/check', {
            method: 'POST',
            credentials: 'include',
            headers: {
              'Accept': 'application/json, text/plain, */*',
              'Content-Type': 'application/json',
              'Cache-Control': 'no-cache',
              'Pragma': 'no-cache',
              'X-Security-Request': 'required'
            },
            body: JSON.stringify({
              companyShareId: $companyShareId,
              boid: ${boid.jsQuoted()},
              userCaptcha: ${captcha.jsQuoted()},
              captchaIdentifier: ${captchaIdentifier.jsQuoted()}
            })
          }).then(function(response) {
            return response.text().then(function(body) {
              IpoResultBridge.onResult(JSON.stringify({
                status: response.status,
                ok: response.ok,
                contentType: response.headers.get('content-type') || '',
                body: body
              }));
            });
          }).catch(function(error) {
            IpoResultBridge.onError(
              error.name === 'AbortError' ? 'CDSC_TIMEOUT' : 'CDSC_UNAVAILABLE'
            );
          });
        })();
    """.trimIndent()

internal fun String.toCaptchaResponse(): CdscCaptchaResponse? {
    val envelope = runCatching { JSONObject(this) }.getOrNull() ?: return null
    val response = runCatching { JSONObject(envelope.optString("body")) }.getOrNull()
        ?: return null
    val body = response.optJSONObject("body") ?: return null
    val captcha = body.optString("captcha").decodeCaptchaImage() ?: return null
    val identifier = body.optString("captchaIdentifier").takeIf(String::isNotBlank)
        ?: return null
    val shareId = envelope.optLong("companyShareId").takeIf { id -> id > 0 }
        ?: return null
    return CdscCaptchaResponse(
        identifier = identifier,
        companyShareId = shareId,
        image = captcha,
    )
}

internal fun String.toSubmitResult(): CdscSubmitResult {
    val envelope = runCatching { JSONObject(this) }.getOrNull()
        ?: return CdscSubmitResult.Failure(CdscTransportIssue.MalformedResponse)
    val response = runCatching { JSONObject(envelope.optString("body")) }.getOrNull()
        ?: return CdscSubmitResult.Failure(CdscTransportIssue.MalformedResponse)
    return CdscResultResponse(
        success = response.optBoolean("success", false),
        message = response.optString("message"),
    ).toSubmitResult()
}

private fun String.decodeCaptchaImage(): ImageBitmap? = runCatching {
    val bytes = Base64.decode(this, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
}.getOrNull()

private fun String.jsQuoted(): String = JSONObject.quote(this)

internal data class CdscCaptchaResponse(
    val identifier: String,
    val companyShareId: Long,
    val image: ImageBitmap,
)
