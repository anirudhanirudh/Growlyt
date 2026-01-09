# Growlyt Integration Credentials Architecture

## Overview

This document explains how authentication and credentials work in Growlyt's External Website Integration Engine (MOD-17). It clarifies the distinction between **Growlyt Platform Credentials** and **User Authentication**, which is a common source of confusion.

## The Three Types of Credentials

### 1. Growlyt OAuth App Credentials (Platform-Level)

**Location**: `credentials-template.yml` / Environment Variables
**Configured by**: Growlyt Platform Administrators (once, during deployment)
**Purpose**: Allow Growlyt to act as a registered OAuth application on external platforms

These are the credentials that identify Growlyt as an application to external platforms like Wix, Shopify, YouTube, etc. They are:

- **Client ID / App ID**: Public identifier for the Growlyt application
- **Client Secret / App Secret**: Private key proving Growlyt's identity

**Example** (from credentials-template.yml):
```yaml
wix:
  client_id: "YOUR_WIX_APP_ID"           # Growlyt's app ID on Wix
  client_secret: "YOUR_WIX_APP_SECRET"   # Growlyt's app secret
  redirect_uri: "https://api.growlyt.site/api/v1/external/cms/wix/callback"
```

**Important**: These credentials are:
- Set up ONCE by Growlyt administrators
- Never seen or entered by end users
- Stored in secure environment variables in production
- The same for ALL users of the Growlyt platform

### 2. User's Platform Credentials (Temporary - OAuth Flow)

**Location**: External platform's login page (never in Growlyt)
**Configured by**: End users
**Purpose**: Authenticate the user to their OWN account on the external platform

When a user clicks "Connect with Wix" or "Connect with Shopify", they are:
1. Redirected to the external platform's login page
2. Logging in with THEIR OWN credentials on that platform
3. Granting Growlyt permission to access their account

**Critical Point**: Growlyt NEVER sees, stores, or handles user login credentials for OAuth-based integrations. Users enter their credentials directly on the external platform's website.

### 3. User's Access Tokens (Stored - After OAuth)

**Location**: Encrypted in Growlyt database (`integrations.credentials` JSONB column)
**Configured by**: Automatically generated after OAuth flow
**Purpose**: Allow Growlyt to make API calls on behalf of the user

After a user completes OAuth:
1. The external platform sends an authorization code to Growlyt
2. Growlyt exchanges this code for access/refresh tokens
3. These tokens are encrypted using AES-256-GCM
4. Stored in the database for future API calls

**Data stored**:
```json
{
  "iv": "base64-encoded-initialization-vector",
  "data": "base64-encoded-encrypted-tokens",
  "encrypted": true
}
```

---

## Authentication Flows by Platform

### OAuth 2.0 Platforms (Wix, Shopify, YouTube, TikTok, Pinterest, Threads)

```
+----------------+        +----------------+        +------------------+
|                |        |                |        |                  |
|  Growlyt UI    |        |   External     |        |   Growlyt API    |
|  (Frontend)    |        |   Platform     |        |   (Backend)      |
|                |        |   (Wix, etc)   |        |                  |
+-------+--------+        +-------+--------+        +--------+---------+
        |                         |                          |
        | 1. User clicks "Connect"|                          |
        |------------------------>|                          |
        |                         |                          |
        | 2. Redirect to platform |                          |
        |        auth page        |                          |
        |<------------------------|                          |
        |                         |                          |
        | 3. User logs in with    |                          |
        |    THEIR credentials    |                          |
        |------------------------>|                          |
        |                         |                          |
        | 4. User grants          |                          |
        |    permission           |                          |
        |------------------------>|                          |
        |                         |                          |
        |                         | 5. Platform sends auth   |
        |                         |    code to Growlyt       |
        |                         |------------------------->|
        |                         |                          |
        |                         |                          | 6. Exchange code
        |                         |                          |    for tokens
        |                         |<-------------------------|
        |                         |                          |
        |                         | 7. Return access tokens  |
        |                         |------------------------->|
        |                         |                          |
        |                         |                          | 8. Encrypt and
        |                         |                          |    store tokens
        |                         |                          |
        | 9. Connection success!  |                          |
        |<---------------------------------------------------|
        |                         |                          |
```

**User Experience**:
1. User clicks "Connect with Wix" in Growlyt
2. Browser opens Wix login page
3. User enters Wix email/password ON WIX.COM
4. Wix shows permission dialog
5. User clicks "Allow"
6. Redirect back to Growlyt
7. Connection complete!

**Key Points**:
- User NEVER enters Wix/Shopify/etc credentials in Growlyt
- Growlyt only receives tokens, not passwords
- Tokens can be revoked by user from the external platform

---

### Application Password / API Key Platforms (WordPress, Ghost)

For platforms that don't support OAuth (or where OAuth is complex to set up), users generate an API key or Application Password on the external platform and enter it in Growlyt.

```
+----------------+        +----------------+        +------------------+
|                |        |                |        |                  |
|  Growlyt UI    |        |   WordPress    |        |   Growlyt API    |
|  (Frontend)    |        |   Admin        |        |   (Backend)      |
|                |        |                |        |                  |
+-------+--------+        +-------+--------+        +--------+---------+
        |                         |                          |
        | 1. User goes to WP      |                          |
        |    Admin separately     |                          |
        |------------------------>|                          |
        |                         |                          |
        | 2. User creates         |                          |
        |    Application Password |                          |
        |------------------------>|                          |
        |                         |                          |
        | 3. WordPress shows      |                          |
        |    password (once only) |                          |
        |<------------------------|                          |
        |                         |                          |
        | 4. User copies password |                          |
        |                         |                          |
        | 5. User enters password |                          |
        |    in Growlyt wizard    |                          |
        |-------------------------------------------------->|
        |                         |                          |
        |                         |                          | 6. Encrypt and
        |                         |                          |    store
        |                         |                          |
        |                         | 7. Verify connection     |
        |                         |<-------------------------|
        |                         |                          |
        |                         | 8. Success               |
        |                         |------------------------->|
        |                         |                          |
        | 9. Connection success!  |                          |
        |<---------------------------------------------------|
        |                         |                          |
```

**Important Distinction**:
- This is NOT the user's WordPress login password
- Application Passwords are special API-only credentials
- They can be revoked without changing the main password
- WordPress generates these with limited scope

**User Experience for WordPress**:
1. User opens WordPress Admin in separate tab
2. Goes to Users > Profile > Application Passwords
3. Creates a password named "Growlyt"
4. Copies the generated password
5. Pastes into Growlyt connection wizard
6. Connection complete!

---

## credentials-template.yml Purpose

The `credentials-template.yml` file is for **Growlyt Platform Administrators**, not end users.

### Who Uses This File?

| Person | Uses This File? | What They Configure |
|--------|----------------|---------------------|
| Growlyt DevOps | YES | OAuth app credentials, encryption keys |
| Growlyt Admin | YES (via env vars) | Same, through deployment config |
| End User | NO | Nothing - they use OAuth or generate app passwords |

### What Credentials Go Here?

| Credential | In This File? | Source |
|------------|--------------|--------|
| Wix App ID/Secret | YES | dev.wix.com (Growlyt's app) |
| Shopify API Key/Secret | YES | partners.shopify.com (Growlyt's app) |
| YouTube OAuth Client | YES | Google Cloud Console (Growlyt's project) |
| Encryption Key | YES | Generated by admin |
| User's Wix Login | NO | User enters on wix.com |
| User's WordPress Password | NO | User enters on their site |

---

## Security Considerations

### Token Storage

User access tokens are stored with:
- **AES-256-GCM encryption**: Industry-standard authenticated encryption
- **Unique IV per credential**: Prevents pattern analysis
- **Encrypted at rest**: Never stored in plaintext

### Token Refresh

OAuth tokens typically expire. Growlyt handles this automatically:
1. Scheduled job checks for expiring tokens every 30 minutes
2. Uses refresh token to get new access token
3. Updates encrypted storage
4. No user action required

### Credential Rotation

If a user wants to disconnect:
1. Growlyt deletes stored tokens
2. User can also revoke access from the external platform
3. Both actions are independent

---

## Environment Variables Reference

For production deployment, use environment variables instead of the YAML file:

```bash
# CMS OAuth
GROWLYT_CMS_WIX_CLIENT_ID=your-wix-app-id
GROWLYT_CMS_WIX_CLIENT_SECRET=your-wix-app-secret
GROWLYT_CMS_SHOPIFY_CLIENT_ID=your-shopify-api-key
GROWLYT_CMS_SHOPIFY_CLIENT_SECRET=your-shopify-api-secret

# Social OAuth
GROWLYT_SOCIAL_YOUTUBE_CLIENT_ID=your-youtube-client-id
GROWLYT_SOCIAL_YOUTUBE_CLIENT_SECRET=your-youtube-client-secret

# Token Encryption (CRITICAL - do not lose)
GROWLYT_TOKEN_ENCRYPTION_KEY=your-32-byte-base64-key
```

---

## Summary Table

| Aspect | OAuth Platforms | API Key Platforms |
|--------|----------------|-------------------|
| Examples | Wix, Shopify, YouTube | WordPress, Ghost |
| User enters credentials in Growlyt? | NO | YES (app password only) |
| User enters credentials where? | External platform | External platform (to generate), then Growlyt |
| What Growlyt stores | Access/Refresh Tokens | API Key / App Password |
| Can user revoke externally? | YES | YES |
| Growlyt sees user's main password? | NEVER | NEVER |

---

## FAQ

**Q: If I'm a Growlyt user, do I need to look at credentials-template.yml?**
A: No. That file is for Growlyt platform administrators only.

**Q: How do I connect my Wix site?**
A: Click "Connect with Wix" in Growlyt. You'll be taken to Wix.com where you log in with YOUR Wix account, then click "Allow".

**Q: How do I connect my WordPress site?**
A: Generate an Application Password in your WordPress admin (Users > Profile), then enter your WordPress username and that password in Growlyt.

**Q: Is my password stored by Growlyt?**
A: No main passwords are ever stored. For OAuth, we store tokens. For WordPress, we store the Application Password (which is not your login password).

**Q: Can I revoke Growlyt's access?**
A: Yes! For OAuth platforms, go to your account settings on that platform and revoke app access. For WordPress, delete the Application Password. You can also disconnect from within Growlyt.

---

## Related Documentation

- [MOD-17 External Website Integration Engine PRD](../PRD.md)
- [CMS Integration Service](../src/main/java/com/growlyt/module/external/service/integration/CmsIntegrationService.java)
- [Integration Service](../src/main/java/com/growlyt/module/integration/service/IntegrationService.java)
