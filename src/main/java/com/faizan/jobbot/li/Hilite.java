package com.faizan.jobbot.li;
import org.openqa.selenium.JavascriptExecutor;
public class Hilite {
    static final String B64 = "KGZ1bmN0aW9uKCl7aWYod2luZG93Ll9faGwpe3JldHVybjt9d2luZG93Ll9faGw9MTtmdW5jdGlvbiBoKGUpe3ZhciB0PWUudGFyZ2V0O2lmKCF0fHwhdC5zdHlsZSl7cmV0dXJuO310LnN0eWxlLm91dGxpbmU9U3RyaW5nLmZyb21DaGFyQ29kZSg1MSkrInB4IHNvbGlkIHJlZCI7c2V0VGltZW91dChmdW5jdGlvbigpe3Quc3R5bGUub3V0bGluZT0iIjt9LDMwMDApO31bImNsaWNrIiwiZm9jdXNpbiIsImlucHV0IiwiY2hhbmdlIl0uZm9yRWFjaChmdW5jdGlvbihuKXtkb2N1bWVudC5hZGRFdmVudExpc3RlbmVyKG4saCx0cnVlKTt9KTt9KSgpOw==";
    static void on(JavascriptExecutor js) {
        try { js.executeScript(new String(java.util.Base64.getDecoder().decode(B64), java.nio.charset.StandardCharsets.UTF_8)); } catch (Exception e) { }
    }
}