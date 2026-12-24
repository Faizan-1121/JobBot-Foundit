package com.faizan.jobbot.li;

public class Js {
    static final String PAGE = """
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        if (!dlg) { return 'NO DIALOG'; }
        return (dlg.innerText || '').indexOf('Work experience') >= 0 ? 'WORKEXP' : 'OTHER';
        """;

    static final String GUARD = """
        var dlg = document.querySelector('dialog[open]') || document.querySelector('dialog');
        var fs = Array.from(dlg.querySelectorAll('input,select,textarea')).filter(function(x) { return x.type !== 'hidden'; });
        var why = [];
        if (fs.length < 7) {
          why.push('fields=' + fs.length);
        } else {
          if (fs[0].value !== 'Test Engineer') { why.push('title=' + fs[0].value); }
          var co = fs[1].value || '';
          if (co.indexOf('Hexaview Technology') !== 0 || co.indexOf('Inc') >= 0) { why.push('company=' + co); }
          if (fs[2].selectedIndex !== 0) { why.push('startMonth is set'); }
          if (fs[3].selectedIndex !== 0) { why.push('startYear is set'); }
        }
        if (why.length > 0) { return 'GUARD FAIL: ' + why.join(' ; '); }
        return 'OK';
        """;

    static final String AFTER = """
        var nl = String.fromCharCode(10);
        var res = [];
        var ds = document.querySelectorAll('dialog');
        res.push('DIALOGS: ' + ds.length);
        for (var i = 0; i < ds.length; i++) {
          var d = ds[i];
          res.push('DLG ' + (i + 1) + ' open=' + d.hasAttribute('open') + ' text=' + (d.innerText || '').split(nl).join(' | ').substring(0, 160));
          var bts = d.querySelectorAll('button');
          for (var b = 0; b < bts.length; b++) {
            res.push('  BTN ' + (b + 1) + ' text=' + (bts[b].innerText || '').split(nl).join(' ').substring(0, 30)
              + ' aria=' + (bts[b].getAttribute('aria-label') || '').substring(0, 40)
              + ' view=' + (bts[b].getAttribute('data-view-name') || ''));
          }
        }
        var main = document.querySelector('dialog[open]') || ds[0];
        res.push('EDIT BUTTONS NOW: ' + main.querySelectorAll("button[data-view-name='edit-section-unify']").length);
        return res.join(nl);
        """;
}