package com.faizan.jobbot.li;

public class EduG {
    static final String CHECK = """
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        if (!dlg) { return 'NO DIALOG'; }
        var t = (dlg.innerText || '').toLowerCase();
        if (t.indexOf('delete education') < 0) { return 'NOT EDUCATION EDIT'; }
        var ds = Array.from(dlg.querySelectorAll('select')).filter(function(s) {
          var f = s.options.length > 0 ? (s.options[0].text || '').trim().toLowerCase() : '';
          return f === 'month' || f === 'year';
        });
        if (ds.length !== 4) { return 'GUARD FAIL: date selects=' + ds.length; }
        for (var i = 0; i < ds.length; i++) { if (ds[i].selectedIndex !== 0) { return 'GUARD FAIL: a date is set'; } }
        return 'OK';
        """;
}