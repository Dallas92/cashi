package com.cashi.feew.config

import io.micrometer.tracing.Tracer
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.ObjectProvider
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
class TraceIdHeaderFilter(
    private val tracer: ObjectProvider<Tracer>,
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        tracer.ifAvailable
            ?.currentSpan()
            ?.context()
            ?.traceId()
            ?.let { response.setHeader(TRACE_ID_HEADER, it) }
        filterChain.doFilter(request, response)
    }

    companion object {
        const val TRACE_ID_HEADER = "X-Trace-Id"
    }
}
