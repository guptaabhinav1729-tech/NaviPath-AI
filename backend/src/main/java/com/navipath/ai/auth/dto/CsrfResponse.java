package com.navipath.ai.auth.dto;

public class CsrfResponse {

    private String csrfToken;
    private String headerName = "X-XSRF-TOKEN";
    private String cookieName = "NAVIPATH_XSRF";

    public CsrfResponse() {
    }

    public CsrfResponse(String csrfToken) {
        this.csrfToken = csrfToken;
        this.headerName = "X-XSRF-TOKEN";
        this.cookieName = "NAVIPATH_XSRF";
    }

    public String getCsrfToken() {
        return csrfToken;
    }

    public void setCsrfToken(String csrfToken) {
        this.csrfToken = csrfToken;
    }

    public String getHeaderName() {
        return headerName;
    }

    public void setHeaderName(String headerName) {
        this.headerName = headerName;
    }

    public String getCookieName() {
        return cookieName;
    }

    public void setCookieName(String cookieName) {
        this.cookieName = cookieName;
    }
}
