package ir.konkur.planner.advisor

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** M7: the advisor settings warn when the key would go over plain HTTP. */
class EndpointSecurityTest {
    @Test fun http_isCleartext() {
        assertTrue(EndpointSecurity.isCleartext("http://ollama.local:11434/v1/chat/completions"))
        assertTrue(EndpointSecurity.isCleartext("  HTTP://192.168.1.5/v1"))
    }

    @Test fun https_andPresets_areNot() {
        assertFalse(EndpointSecurity.isCleartext("https://api.openai.com/v1/chat/completions"))
        assertFalse(EndpointSecurity.isCleartext(""))
        Providers.ALL.forEach { assertFalse(it.id, EndpointSecurity.isCleartext(it.endpoint)) }
    }

    @Test fun warning_isPersian_andNamesHttp() {
        assertTrue(EndpointSecurity.WARNING.contains("http://"))
        assertTrue(EndpointSecurity.WARNING.contains("رمزگذاری"))
    }
}
