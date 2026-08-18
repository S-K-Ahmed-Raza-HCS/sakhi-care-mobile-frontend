package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.dto.PrivacyComponentDto
import com.buildsol.sakhicare.data.remote.dto.PrivacyScreenDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object MockPrivacyDataProvider {

    val privacyScreen = PrivacyScreenDto(
        screenKey = "PRIVACY_POLICY_SCREEN",
        version = 1,
        components = listOf(

            // ---------------------------------------------------------
            // Header
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c1a01b23-7a91-492e-9d22-123456789abc",
                type = "HEADER_TITLE",
                order = 1,
                actionUrl = null,
                style = buildJsonObject {
                    put("fontSize", 24)
                    put("fontWeight", "BOLD")
                },
                content = buildJsonObject {
                    put("title", "Privacy & Terms of Service")
                    put(
                        "subtitle",
                        "Please review and accept our policies to continue."
                    )
                }
            ),

            // ---------------------------------------------------------
            // Terms checkbox
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c2b01b23-7a91-492e-9d22-987654321def",
                type = "PRIVACY_CHECKBOX",
                order = 2,
                actionUrl = null,
                style = buildJsonObject {
                    put("isRequired", true)
                    put("policyKey", "TERMS_AND_CONDITIONS")
                    put(
                        "linkUrl",
                        "https://example.com/terms"
                    )
                },
                content = buildJsonObject {
                    put(
                        "labelText",
                        "I agree to the Terms of Service and End User License Agreement."
                    )
                    put(
                        "linkText",
                        "Read Terms"
                    )
                }
            ),

            // ---------------------------------------------------------
            // Privacy checkbox
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c3b01b23-7a91-492e-9d22-111111111111",
                type = "PRIVACY_CHECKBOX",
                order = 3,
                actionUrl = null,
                style = buildJsonObject {
                    put("isRequired", true)
                    put("policyKey", "PRIVACY_POLICY")
                    put(
                        "linkUrl",
                        "https://example.com/privacy"
                    )
                },
                content = buildJsonObject {
                    put(
                        "labelText",
                        "I agree to the Privacy Policy."
                    )
                    put(
                        "linkText",
                        "Read Privacy Policy"
                    )
                }
            ),

            // ---------------------------------------------------------
            // Marketing checkbox
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c4b01b23-7a91-492e-9d22-222222222222",
                type = "PRIVACY_CHECKBOX",
                order = 4,
                actionUrl = null,
                style = buildJsonObject {
                    put("isRequired", false)
                    put("policyKey", "MARKETING_CONSENT")
                },
                content = buildJsonObject {
                    put(
                        "labelText",
                        "I would like to receive updates and promotional communications."
                    )
                }
            ),

            // ---------------------------------------------------------
            // Accept button
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c5e01b23-7a91-492e-9d22-321987654333",
                type = "ACTION_BUTTON",
                order = 5,
                actionUrl = "app://navigation/home",
                style = buildJsonObject {
                    put("buttonStyle", "PRIMARY")
                    put("requiresValidation", true)
                },
                content = buildJsonObject {
                    put(
                        "buttonText",
                        "Accept & Continue"
                    )
                }
            ),

            // ---------------------------------------------------------
            // Rich consent tile
            // ---------------------------------------------------------
            PrivacyComponentDto(
                id = "c6f01b23-7a91-492e-9d22-111111111111",
                type = "CHECKBOX_CONSENT_TILE",
                order = 6,
                actionUrl = null,
                style = buildJsonObject {
                    put("isRequired", true)
                    put(
                        "policyKey",
                        "TERMS_AND_PRIVACY_CONSENT"
                    )

                    put(
                        "spans",
                        buildJsonObject {
                            put(
                                "terms",
                                buildJsonObject {
                                    put(
                                        "action",
                                        buildJsonObject {
                                            put(
                                                "type",
                                                "OPEN_WEBVIEW"
                                            )
                                            put(
                                                "url",
                                                "https://example.com/terms"
                                            )
                                        }
                                    )
                                }
                            )

                            put(
                                "privacy_policy",
                                buildJsonObject {
                                    put(
                                        "action",
                                        buildJsonObject {
                                            put(
                                                "type",
                                                "NAVIGATE_SCREEN"
                                            )
                                            put(
                                                "screenKey",
                                                "PRIVACY_POLICY_SCREEN"
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                },
                content = buildJsonObject {
                    put(
                        "label",
                        "I agree to the {terms} and {privacy_policy}."
                    )

                    put(
                        "spanTexts",
                        buildJsonObject {
                            put(
                                "terms",
                                "Terms of Service"
                            )
                            put(
                                "privacy_policy",
                                "Privacy Policy"
                            )
                        }
                    )

                    put(
                        "rawText",
                        "I agree to the {terms} and {privacy_policy}."
                    )
                }
            )
        )
    )
}