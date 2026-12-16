package com.example.util

import com.example.data.model.StudioCatalogConstants
import com.example.data.model.StudioPackage
import com.example.data.model.StudioProfile
import com.example.data.model.normalizeWhatsappNumber

object PublicFormHtmlGenerator {

    fun buildInquiryHtml(
        profile: StudioProfile,
        packages: List<StudioPackage>,
    ): String {
        val brand = profile.publicFormBrand.ifBlank { profile.studioName }.uppercase()
        val waNumber = normalizeWhatsappNumber(profile.phone)
        val eventOptions = StudioCatalogConstants.eventTypes.joinToString("\n") { type ->
            "<option value=\"${escapeHtml(type)}\">${escapeHtml(type)}</option>"
        }
        val sourceOptions = StudioCatalogConstants.leadSources.joinToString("\n") { src ->
            "<option value=\"${escapeHtml(src)}\">${escapeHtml(src)}</option>"
        }

        return """
<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>INQUIRY · ${escapeHtml(brand)}</title>
  <style>
    :root { --bg:#F4F6FA; --card:#FFFFFF; --text:#0F172A; --muted:#475569; --border:#D3D9E6; --accent:#111115; }
    * { box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
    body { margin:0; padding:24px 16px; background:var(--bg); color:var(--text); }
    .wrap { max-width:520px; margin:0 auto; background:var(--card); border:1px solid var(--border); border-radius:20px; padding:24px; box-shadow:0 8px 24px rgba(15,23,42,0.06); }
    .pill { display:inline-block; background:var(--accent); color:#fff; font-size:11px; font-weight:700; letter-spacing:1.6px; padding:5px 12px; border-radius:999px; }
    h1 { margin:10px 0 4px; font-size:24px; letter-spacing:0.6px; }
    .sub { margin:0 0 18px; font-size:13px; color:var(--muted); }
    label { display:block; font-size:13px; font-weight:600; margin:14px 0 6px; }
    input, select, textarea { width:100%; padding:12px 14px; border:1px solid var(--border); border-radius:12px; background:#F8FAFC; font-size:14px; color:var(--text); }
    .wa-row { display:flex; gap:8px; align-items:center; }
    .wa-prefix { padding:12px 12px; border:1px solid var(--border); border-radius:12px; background:#EBF0F7; font-weight:700; font-size:14px; }
    button { width:100%; margin-top:20px; padding:14px; border:0; border-radius:14px; background:var(--accent); color:#fff; font-size:15px; font-weight:700; cursor:pointer; }
  </style>
</head>
<body>
  <div class="wrap">
    <span class="pill">INQUIRY</span>
    <h1>${escapeHtml(brand)}</h1>
    <p class="sub">Isi detail acara Anda untuk cek ketersediaan jadwal.</p>
    <form id="inquiryForm">
      <label for="name">Nama</label>
      <input id="name" required placeholder="Nama Anda" />

      <label for="phone">WhatsApp</label>
      <div class="wa-row">
        <span class="wa-prefix">+62</span>
        <input id="phone" type="tel" required placeholder="812 3456 7890" />
      </div>

      <label for="eventType">Kategori Acara</label>
      <select id="eventType">$eventOptions</select>

      <label for="source">Dari mana kamu mengetahui kami</label>
      <select id="source">$sourceOptions</select>

      <label for="location">Lokasi Acara</label>
      <input id="location" placeholder="Kota / Venue" />

      <label for="eventDate">Tanggal Acara</label>
      <input id="eventDate" placeholder="dd/mm/tttt" />

      <label for="notes">Catatan</label>
      <textarea id="notes" rows="3" placeholder="Ceritakan konsep acara atau pertanyaan Anda..."></textarea>

      <button type="submit">Kirim Inquiry via WhatsApp</button>
    </form>
  </div>
  <script>
    document.getElementById('inquiryForm').addEventListener('submit', function(e) {
      e.preventDefault();
      var name = document.getElementById('name').value.trim();
      var phone = document.getElementById('phone').value.trim();
      var eventType = document.getElementById('eventType').value;
      var source = document.getElementById('source').value;
      var location = document.getElementById('location').value.trim();
      var eventDate = document.getElementById('eventDate').value.trim();
      var notes = document.getElementById('notes').value.trim();
      var msg = "Halo ${escapeHtml(brand)}! Saya ingin mengirim INQUIRY:%0A"
        + "• Nama: " + encodeURIComponent(name) + "%0A"
        + "• WhatsApp: +62 " + encodeURIComponent(phone) + "%0A"
        + "• Kategori Acara: " + encodeURIComponent(eventType) + "%0A"
        + "• Dari mana kamu mengetahui kami: " + encodeURIComponent(source) + "%0A"
        + "• Lokasi Acara: " + encodeURIComponent(location || "-") + "%0A"
        + "• Tanggal Acara: " + encodeURIComponent(eventDate || "-") + "%0A"
        + "• Catatan: " + encodeURIComponent(notes || "-");
      window.open("https://wa.me/$waNumber?text=" + msg, "_blank");
    });
  </script>
</body>
</html>
        """.trimIndent()
    }

    private fun escapeHtml(input: String): String =
        input.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
