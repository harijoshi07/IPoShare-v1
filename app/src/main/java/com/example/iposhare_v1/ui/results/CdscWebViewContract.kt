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
            return fetch('/result/companyShares/fileUploaded', {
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
                  throw new Error('No CDSC company share match for ' + ${symbol.jsQuoted()});
                }
                return selected;
              });
            });
          }

          resolveCompanyShare().then(function(companyShare) {
            return fetch('/result/captcha/reload/' + ${captchaIdentifier.jsQuoted()}, {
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
                  url: response.url,
                  contentType: response.headers.get('content-type') || '',
                  companyShareId: companyShare.id,
                  companyShareName: companyShare.name || '',
                  body: body
                }));
              });
            });
          }).catch(function(error) {
            IpoResultBridge.onError('Captcha fetch failed: ' + error.message);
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
          fetch('/result/result/check', {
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
                url: response.url,
                contentType: response.headers.get('content-type') || '',
                body: body
              }));
            });
          }).catch(function(error) {
            IpoResultBridge.onError('Result fetch failed: ' + error.message);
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
        ?: return CdscSubmitResult.Failure("CDSC returned an invalid response.")
    val response = runCatching { JSONObject(envelope.optString("body")) }.getOrNull()
        ?: return CdscSubmitResult.Failure(
            "Could not check result from CDSC. HTTP " +
                "${envelope.optInt("status")} ${envelope.optString("contentType")}",
        )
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
