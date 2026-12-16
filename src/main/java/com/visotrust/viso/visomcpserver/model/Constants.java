/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model;

public class Constants {
    // Kept identical to the Client API's URL_REGEX so a homepage it would reject fails here first.
    public static final String URL_REGEX =
            "(?i)(?:https?:\\/\\/)?(?:(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.){1,126}(?:[a-z]{2,63}|xn--[a-z0-9](?:[a-z0-9-]{0,57}[a-z0-9])?)|\\d{1,3}(?:\\.\\d{1,3}){3})\\.?(?::\\d{1,5})?(?:[\\/?#][^\\s]*)?";
}
