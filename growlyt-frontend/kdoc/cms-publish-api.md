# CMS Publishing API Documentation

## Overview

The CMS Publishing API allows Growlyt to publish content directly to connected external CMS platforms (currently WordPress). This API is part of the External Integration module.

**Base URL:** `/api/v1/organizations/{organizationId}/external/publish`

**Authentication:** Bearer token (JWT) required in `Authorization` header.

**Authorization:** User must have `EXTERNAL_WRITE` permission for publish operations or `EXTERNAL_READ` for read operations.

---

## Endpoints

### 1. Publish Content Immediately

Publishes an article to an external CMS immediately.

**Endpoint:** `POST /api/v1/organizations/{organizationId}/external/publish`

**Request Body:**
```json
{
  "externalSiteId": "uuid",
  "sourceArticleId": "uuid",
  "sourceType": "ARTICLE",
  "title": "10 Benefits of Organic Living",
  "content": "<h1>Introduction</h1><p>HTML content here...</p>",
  "excerpt": "Discover the health benefits of organic living...",
  "slug": "10-benefits-of-organic-living",
  "status": "publish",
  "featuredImageUrl": "https://example.com/image.jpg",
  "categories": ["Health", "Lifestyle"],
  "tags": ["organic", "wellness", "health"],
  "meta": {
    "seo_title": "Custom SEO Title",
    "seo_description": "Custom meta description"
  }
}
```

**Request Fields:**
| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `externalSiteId` | UUID | Yes | Target external site ID |
| `sourceArticleId` | UUID | Yes | Source article ID from Growlyt |
| `sourceType` | String | No | Source type: `ARTICLE`, `PAGE` |
| `title` | String | No | Content title (uses article title if not provided) |
| `content` | String | No | HTML content (uses article content if not provided) |
| `excerpt` | String | No | Post excerpt/summary |
| `slug` | String | No | Custom URL slug |
| `status` | String | No | Post status: `publish`, `draft`, `scheduled` (default: `publish`) |
| `featuredImageUrl` | String | No | Featured image URL |
| `categories` | Array | No | Category names to assign |
| `tags` | Array | No | Tag names to assign |
| `meta` | Object | No | Additional metadata |

**Response (202 Accepted):**
```json
{
  "publishId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PUBLISHED",
  "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
  "siteName": "Organicinspire",
  "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
  "title": "10 Benefits of Organic Living",
  "publishedUrl": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/",
  "externalPostId": "12345",
  "message": "Successfully published to WordPress",
  "publishedAt": "2024-01-15T10:30:00Z",
  "createdAt": "2024-01-15T10:29:55Z"
}
```

**Status Values:**
| Status | Description |
|--------|-------------|
| `PENDING` | Publish queued |
| `PUBLISHING` | Currently publishing |
| `PUBLISHED` | Successfully published |
| `FAILED` | Publish failed |
| `UPDATED` | Content was updated |
| `DELETED` | Content was deleted from CMS |
| `SCHEDULED` | Scheduled for future publishing |

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/publish" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
    "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
    "title": "Test Post from Growlyt",
    "content": "<h1>Hello</h1><p>This is a test post.</p>",
    "status": "draft"
  }'
```

---

### 2. Schedule Publish

Schedules an article to be published at a future time.

**Endpoint:** `POST /api/v1/organizations/{organizationId}/external/publish/schedule`

**Request Body:**
```json
{
  "externalSiteId": "uuid",
  "sourceArticleId": "uuid",
  "scheduledAt": "2024-01-20T10:00:00Z",
  "publishOptions": {
    "status": "scheduled",
    "categories": ["Health"],
    "tags": ["organic"],
    "featuredImageUrl": "https://example.com/image.jpg",
    "excerpt": "A brief summary...",
    "slug": "custom-slug",
    "title": "Custom Title Override"
  }
}
```

**Response (201 Created):**
```json
{
  "publishId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SCHEDULED",
  "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
  "siteName": "Organicinspire",
  "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
  "scheduledAt": "2024-01-20T10:00:00Z",
  "message": "Content scheduled for publishing",
  "createdAt": "2024-01-15T10:29:55Z"
}
```

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/schedule" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
    "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
    "scheduledAt": "2024-01-20T10:00:00Z",
    "publishOptions": {
      "status": "scheduled",
      "categories": ["Health"]
    }
  }'
```

---

### 3. Get Publish Status

Retrieves detailed status of a specific publish operation.

**Endpoint:** `GET /api/v1/organizations/{organizationId}/external/publish/{publishId}`

**Response (200 OK):**
```json
{
  "publishId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PUBLISHED",
  "sourceType": "ARTICLE",
  "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
  "siteName": "Organicinspire",
  "siteUrl": "https://organicinspire.com",
  "cmsType": "WORDPRESS",
  "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
  "title": "10 Benefits of Organic Living",
  "publishedUrl": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/",
  "externalPostId": "12345",
  "responseCode": 201,
  "responseData": {
    "id": 12345,
    "link": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/"
  },
  "publishedAt": "2024-01-15T10:30:00Z",
  "createdAt": "2024-01-15T10:29:55Z",
  "createdBy": "user-uuid"
}
```

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/{publishId}" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

### 4. Update Published Content

Updates content that was previously published to the CMS.

**Endpoint:** `POST /api/v1/organizations/{organizationId}/external/publish/{publishId}/update`

**Request Body:**
```json
{
  "title": "Updated Title",
  "content": "<h1>Updated Content</h1><p>New content here...</p>",
  "excerpt": "Updated excerpt...",
  "categories": ["Health", "Wellness"],
  "tags": ["organic", "updated"],
  "featuredImageUrl": "https://example.com/new-image.jpg"
}
```

**Response (200 OK):**
```json
{
  "publishId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "UPDATED",
  "siteName": "Organicinspire",
  "publishedUrl": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/",
  "message": "Content updated successfully"
}
```

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/{publishId}/update" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated: 10 Benefits of Organic Living",
    "content": "<h1>Updated Content</h1><p>New content here...</p>"
  }'
```

---

### 5. Delete from CMS

Deletes published content from the external CMS.

**Endpoint:** `POST /api/v1/organizations/{organizationId}/external/publish/{publishId}/delete`

**Response (200 OK):**
```json
{
  "publishId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "DELETED",
  "siteName": "Organicinspire",
  "message": "Content deleted from CMS"
}
```

**cURL Example:**
```bash
curl -X POST "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/{publishId}/delete" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

### 6. Get Publish History

Retrieves paginated publish history for the organization.

**Endpoint:** `GET /api/v1/organizations/{organizationId}/external/publish/history`

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | int | 0 | Page number (0-based) |
| `size` | int | 20 | Page size |
| `sortBy` | string | createdAt | Sort field |
| `sortDir` | string | DESC | Sort direction: `ASC` or `DESC` |

**Response (200 OK):**
```json
{
  "content": [
    {
      "publishId": "550e8400-e29b-41d4-a716-446655440000",
      "status": "PUBLISHED",
      "externalSiteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
      "siteName": "Organicinspire",
      "sourceArticleId": "123e4567-e89b-12d3-a456-426614174000",
      "title": "10 Benefits of Organic Living",
      "publishedUrl": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/",
      "publishedAt": "2024-01-15T10:30:00Z",
      "createdAt": "2024-01-15T10:29:55Z"
    }
  ],
  "totalElements": 50,
  "totalPages": 3,
  "size": 20,
  "number": 0
}
```

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/history?page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

### 7. Get Publish History by Site

Retrieves publish history for a specific site.

**Endpoint:** `GET /api/v1/organizations/{organizationId}/external/publish/history/site/{siteId}`

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | int | 0 | Page number |
| `size` | int | 20 | Page size |

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/history/site/{siteId}" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

### 8. Get Publish Summary

Retrieves summary statistics for publish operations.

**Endpoint:** `GET /api/v1/organizations/{organizationId}/external/publish/summary`

**Response (200 OK):**
```json
{
  "totalPublishes": 150,
  "successfulPublishes": 140,
  "failedPublishes": 5,
  "pendingPublishes": 5,
  "countBySite": {
    "Organicinspire": 100,
    "HealthBlog": 50
  },
  "recentPublishes": [
    {
      "publishId": "...",
      "status": "PUBLISHED",
      "title": "Latest Post",
      "publishedAt": "2024-01-15T10:30:00Z"
    }
  ]
}
```

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/summary" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

### 9. Get Article Publish Status

Retrieves the publish status of an article across all connected sites.

**Endpoint:** `GET /api/v1/organizations/{organizationId}/external/publish/article/{articleId}/status`

**Response (200 OK):**
```json
{
  "articleId": "123e4567-e89b-12d3-a456-426614174000",
  "title": "10 Benefits of Organic Living",
  "sites": [
    {
      "siteId": "6716b50c-19fc-419e-9409-bdbe34ed43ce",
      "siteName": "Organicinspire",
      "siteUrl": "https://organicinspire.com",
      "cmsType": "WORDPRESS",
      "isPublished": true,
      "publishedUrl": "https://organicinspire.com/2024/01/10-benefits-of-organic-living/",
      "lastStatus": "PUBLISHED",
      "lastPublishedAt": "2024-01-15T10:30:00Z"
    },
    {
      "siteId": "another-site-uuid",
      "siteName": "HealthBlog",
      "siteUrl": "https://healthblog.com",
      "cmsType": "WORDPRESS",
      "isPublished": false,
      "lastStatus": null,
      "lastPublishedAt": null
    }
  ]
}
```

**cURL Example:**
```bash
curl -X GET "http://localhost:8080/api/v1/organizations/{orgId}/external/publish/article/{articleId}/status" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Error Responses

### 400 Bad Request
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "External site ID is required"
}
```

### 401 Unauthorized
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired token"
}
```

### 403 Forbidden
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Insufficient permissions for EXTERNAL_WRITE"
}
```

### 404 Not Found
```json
{
  "status": 404,
  "error": "Not Found",
  "message": "External site not found"
}
```

### 500 Internal Server Error
```json
{
  "status": 500,
  "error": "Internal Server Error",
  "message": "Failed to publish to WordPress: Connection refused"
}
```

---

## WordPress-Specific Notes

### Requirements
- Site must have CMS connection with status `CONNECTED`
- WordPress site must have Application Passwords enabled
- User credentials must have `edit_posts` capability

### Supported Features
| Feature | Supported |
|---------|-----------|
| Posts | ✅ |
| Pages | ✅ |
| Featured Images | ✅ (URL must be accessible) |
| Categories | ✅ (created if not exists) |
| Tags | ✅ (created if not exists) |
| Custom Slug | ✅ |
| Scheduling | ✅ |
| Drafts | ✅ |
| Updates | ✅ |
| Deletions | ✅ |

### Category Handling
- If categories don't exist in WordPress, they will be created automatically
- Pass category names (not IDs)

### Tag Handling
- Tags are created automatically if they don't exist
- Pass tag names (not IDs)

---

## Backend Reference Files

| File | Location |
|------|----------|
| Controller | `growlyt-backend/src/main/java/com/growlyt/module/external/controller/CmsPublishController.java` |
| Service | `growlyt-backend/src/main/java/com/growlyt/module/external/service/CmsPublishService.java` |
| DTOs | `growlyt-backend/src/main/java/com/growlyt/module/external/dto/CmsPublishDto.java` |
| WordPress Client | `growlyt-backend/src/main/java/com/growlyt/module/external/service/cms/WordPressClient.java` |
