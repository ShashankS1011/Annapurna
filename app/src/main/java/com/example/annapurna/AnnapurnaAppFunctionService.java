// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Service helper for Android AppFunctions voice assistant shortcut execution.
 */
public class AnnapurnaAppFunctionService {

    private AnnapurnaAppFunctionService() {
    }

    public static String formatAppFunctionResponse(String functionName, String parameterValue) {
        String fn = functionName != null ? functionName : "openRecipe";
        String param = parameterValue != null ? parameterValue : "";
        return String.format(Locale.US, "APP_FUNCTION_OK|fn=%s|param=%s", fn, param);
    }
}
