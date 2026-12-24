package com.faizan.jobbot.li;

public class Js2 {
    static final String READ = """
        var nl = String.fromCharCode(10);
        var res = [];
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        var cl = dlg.cloneNode(true);
        cl.querySelectorAll('select,option,svg,style,script').forEach(function(x) { x.remove(); });
        var txt = (cl.textContent || '').split(nl).join(' ').replace(/ +/g, ' ').trim();
        res.push('TEXT: ' + txt.substring(0, 700));
        function lab(f) {
          var s = f.getAttribute('aria-label') || '';
          if (!s && f.id) { var l = dlg.querySelector('label[for="' + f.id + '"]'); if (l) { s = l.innerText; } }
          if (!s) { var c = f.closest('label'); if (c) { s = c.innerText; } }
          if (!s) { s = f.getAttribute('placeholder') || ''; }
          if (!s) {
            var p = f.parentElement;
            for (var u = 0; u < 4 && p && !s; u++) {
              var pl = p.querySelector('label');
              if (pl && pl.innerText) { s = pl.innerText; }
              p = p.parentElement;
            }
          }
          return s.split(nl).join(' ').substring(0, 80);
        }
        var fields = dlg.querySelectorAll('input,select,textarea');
        for (var k = 0; k < fields.length; k++) {
          var f = fields[k];
          if (f.type === 'hidden') { continue; }
          var fs = f.closest('fieldset');
          var lg = fs ? fs.querySelector('legend') : null;
          var line = 'F' + (k + 1) + ' <' + f.tagName + '> type=' + f.type + ' req=' + f.required + ' label=' + lab(f) + ' legend=' + (lg ? lg.innerText.split(nl).join(' ').substring(0, 80) : '');
          if (f.tagName === 'SELECT') {
            var o = f.options;
            line += ' selected=' + (o[f.selectedIndex] ? o[f.selectedIndex].text.substring(0, 40) : '') + ' options=' + o.length;
            if (o.length <= 8) {
              var ot = [];
              for (var j = 0; j < o.length; j++) { ot.push(o[j].text.substring(0, 25)); }
              line += ' [' + ot.join(' ; ') + ']';
            }
          } else if (f.type === 'radio' || f.type === 'checkbox') {
            line += ' checked=' + f.checked;
          } else if (f.type === 'file') {
            line += ' FILE INPUT';
          } else {
            line += ' value=' + (f.value || '').substring(0, 40);
          }
          res.push(line);
        }
        var bts = dlg.querySelectorAll('button');
        var bl = [];
        for (var b = 0; b < bts.length; b++) {
          bl.push((bts[b].innerText || '').split(nl).join(' ').substring(0, 25) + '#' + (bts[b].getAttribute('data-view-name') || ''));
        }
        res.push('BUTTONS: ' + bl.join(' ; '));
        dlg.querySelectorAll('[role=alert],[aria-invalid=true]').forEach(function(x) {
          res.push('INVALID/ALERT: ' + (x.innerText || lab(x) || '').split(nl).join(' ').substring(0, 100));
        });
        return res.join(nl);
        """;
}