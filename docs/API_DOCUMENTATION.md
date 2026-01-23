# Music Player Server API Documentation

This document provides a comprehensive guide for client developers to integrate with the Music Player Server. It includes details on data structures, authentication, and specific API endpoints.

## 1. Overview

*   **Base URL**: `http://localhost:8080` (Default).
*   **Note**: The Client App supports dynamic configuration of the Base URL via the Login or Settings screen.
*   **API Prefix**: `/api`
*   **Date Format**: ISO 8601 or `yyyy-MM-dd HH:mm:ss` string (FastJson default).
*   **Encoding**: UTF-8
*   **Static Resources**: All file URLs (avatar, music, cover) are relative paths (e.g., `uploads/...`). Client **MUST** prepend the Base URL to access them. These resources are public.


## 2. Authentication

The API uses **JWT (JSON Web Token)** for authentication.

*   **Header**: Include the token in the `Authorization` header for protected endpoints.
*   **Format**: `Bearer <your_token_here>`
*   **Example**: `Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...`

### Token Lifecycle
1.  Call `/api/user/login` with username and password.
2.  Receive a JWT token in the response `data`.
3.  Store this token securely (e.g., SharedPreferences, EncryptedFile, or Keystore on Android).
4.  Send this token in the header for all subsequent protected requests.
5.  If the server returns `401 Unauthorized`, the token is invalid or expired. Redirect the user to login.

## 3. Response Structure

All API responses follow a standard JSON envelope structure:

```json
{
  "code": 200,          // Status Code (200 = Success)
  "message": "Success", // Description message
  "data": { ... }       // Actual payload (Object, List, or null)
}
```

### Common Status Codes (`code` field)

| Code | Description | Meaning |
| :--- | :--- | :--- |
| **200** | Success | Request processed successfully. |
| **500** | System Error | Internal server error. |
| **400** | Validation Failed | Invalid parameters or request format. |
| **401** | Unauthorized | Invalid or missing JWT token. |
| **403** | Forbidden | User authentication valid but permissions insufficient (e.g., not Admin). |
| **404** | Not Found | Resource not found. |
| **500** | Business/System Error | Logic failure (e.g., "Username exists", "Password incorrect"). **Client should display the `message` field to the user.** |


## 4. API Endpoints

### 4.1 User Management (`/api/user`)

#### 4.1.1 Login

*   **URL**: `/api/user/login`
*   **Method**: `POST`
*   **Description**: Authenticate a user and retrieve a JWT token.
*   **Public**: Yes

**Request Body (JSON):**
```json
{
  "username": "user1",
  "password": "password123"
}
```

**Response Data (`data`):**
Returns the JWT Token string.
```json
"eyJhbGciOiJIUzI1NiJ9..."
```

#### 4.1.2 Register

*   **URL**: `/api/user/register`
*   **Method**: `POST`
*   **Description**: Create a new user account.
*   **Public**: Yes

**Request Body (JSON):**
```json
{
  "username": "newuser",
  "password": "password123",
  "nickname": "Music Lover"
}
```

**Response Data (`data`):**
Returns the created User object.
```json
{
  "uid": 1,
  "username": "newuser",
  "nickname": "Music Lover",
  "role": "user",
  "status": 1,
  "createTime": "2023-10-27T10:00:00"
  // ... other user fields
}
```

#### 4.1.3 Get Profile

*   **URL**: `/api/user/profile`
*   **Method**: `GET`
*   **Description**: Get user details.
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | User ID to fetch. |

**Response Data (`data`):**
```json
{
  "uid": 1,
  "username": "user1",
  "nickname": "My Nickname",
  "avatarUrl": "uploads/avatar/default.png",
  "role": "user",
  "status": 1
}
```

#### 4.1.4 Update Profile

*   **URL**: `/api/user/update`
*   **Method**: `POST`
*   **Description**: Update nickname or avatar URL.
*   **Auth Required**: Yes

**Parameters (Query/Form):**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | User ID. |
| `nickname` | String | No | New nickname. |
| `avatarUrl` | String | No | New avatar URL string. |

**Response Data (`data`):**
Returns success message string.

#### 4.1.5 Upload Avatar

*   **URL**: `/api/user/avatar`
*   **Method**: `POST`
*   **Content-Type**: `multipart/form-data`
*   **Description**: Upload an image file to set as avatar.
*   **Auth Required**: Yes

**Parameters (Form Data):**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `file` | File | Yes | Image file (jpg, png). |

**Response Data (`data`):**
Returns the publicly accessible URL of the uploaded image.
```json
"uploads/2023/10/avatar_123.jpg"
```

---

### 4.2 Music Management (`/api/music`)

#### 4.2.1 List Music

*   **URL**: `/api/music/list`
*   **Method**: `GET`
*   **Description**: Get a paginated list of all songs.
*   **Auth Required**: Yes (usually, depending on config)

**Parameters:**
| Name | Type | Required | Default | Description |
| :--- | :--- | :--- | :--- | :--- |
| `page` | Integer | No | 1 | Page number. |
| `size` | Integer | No | 20 | Items per page. |

**Response Data (`data`):**
Returns a list of Music objects.
```json
[
  {
    "mid": 101,
    "title": "Nocturne",
    "artist": "Jay Chou",
    "album": "November's Chopin",
    "duration": 240, // Seconds
    "fileUrl": "uploads/music/...",
    "coverUrl": "uploads/cover/...",
    "lyricUrl": "uploads/lyric/...",
    "playCount": 0
  },
  ...
]
```

#### 4.2.2 Search Music

*   **URL**: `/api/music/search`
*   **Method**: `GET`
*   **Description**: Search for music.
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `keyword` | String | Yes | Search term. |
| `type` | String | No | Scope: `title`, `artist`, or `album`. |

**Response Data (`data`):**
Returns a List of Music objects matching the query.

#### 4.2.3 Upload Music (Admin Only)

*   **URL**: `/api/music/add`
*   **Method**: `POST`
*   **Content-Type**: `multipart/form-data`
*   **Description**: Admin upload of a new song.
*   **Auth Required**: Yes (Role=admin)

**Parameters (Form Data):**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `title` | String | Yes | Song Title. |
| `artist` | String | Yes | Artist Name. |
| `album` | String | No | Album Name. |
| `file` | File | Yes | Audio file (mp3, flac, etc). |
| `cover` | File | No | Cover image file. |
| `lyric` | File | No | Lyric file (lrc). |

**Response Data (`data`):**
Returns the created Music object.

#### 4.2.4 Delete Music (Admin Only)

*   **URL**: `/api/music/delete`
*   **Method**: `POST`
*   **Description**: Delete a song.
*   **Auth Required**: Yes (Role=admin)

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `mid` | Integer | Yes | Music ID to delete. |

**Response Data (`data`):**
Returns success message.

---

### 4.3 Playlist Management (`/api/playlist`)

#### 4.3.1 Create Playlist

*   **URL**: `/api/playlist/create`
*   **Method**: `POST`
*   **Content-Type**: `multipart/form-data`
*   **Auth Required**: Yes

**Parameters (Form Data):**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | Current User ID. |
| `name` | String | Yes | Playlist Name. |
| `description` | String | No | Playlist Description. |
| `cover` | File | No | Cover Image file. |

**Response Data (`data`):**
Returns the created Playlist object.

#### 4.3.2 Get My Playlists

*   **URL**: `/api/playlist/my`
*   **Method**: `GET`
*   **Description**: List playlists owned by a user.
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | User ID. |

**Response Data (`data`):**
Returns a list of Playlist objects.
```json
[
  {
    "pid": 1,
    "uid": 1,
    "name": "My Favorites",
    "songCount": 5,
    "coverUrl": null
  }
]
```

#### 4.3.3 Playlist Details

*   **URL**: `/api/playlist/detail`
*   **Method**: `GET`
*   **Description**: Get playlist info AND the songs in it.
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `pid` | Integer | Yes | Playlist ID. |

**Response Data (`data`):**
Returns a composite object.
```json
{
  "playlist": {
    "pid": 1,
    "name": "My Favorites",
    "description": "...",
    "songCount": 5,
    "uid": 1
  },
  "songs": [
    { "mid": 101, "title": "Song A", ... },
    { "mid": 102, "title": "Song B", ... }
  ]
}
```

#### 4.3.4 Add Song to Playlist

*   **URL**: `/api/playlist/addSong`
*   **Method**: `POST`
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | User ID (for ownership check). |

**Request Body (JSON):**
```json
{
  "pid": 1,
  "mid": 101
}
```

**Response Data (`data`):**
Success message.

#### 4.3.5 Remove Song from Playlist

*   **URL**: `/api/playlist/removeSong`
*   **Method**: `POST`
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `pid` | Integer | Yes | Playlist ID. |
| `mid` | Integer | Yes | Music ID. |
| `uid` | Integer | Yes | User ID. |

**Response Data (`data`):**
Success message.

#### 4.3.6 Delete Playlist

*   **URL**: `/api/playlist/delete`
*   **Method**: `POST`
*   **Auth Required**: Yes

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `pid` | Integer | Yes | Playlist ID. |
| `uid` | Integer | Yes | User ID. |

**Response Data (`data`):**
Success message.

---

### 4.4 Admin Management (`/api/admin`)

#### 4.4.1 Ban User

*   **URL**: `/api/admin/user/ban`
*   **Method**: `POST`
*   **Description**: Ban a user (set status to 0).
*   **Auth Required**: Yes (Role=admin)

**Parameters:**
| Name | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | Integer | Yes | User ID to ban. |

**Response Data (`data`):**
Success message.

## 5. Data Models

### 5.1 User
```json
{
  "uid": 1,                  // Integer, ID
  "username": "user1",       // String
  "nickname": "Nick",        // String
  "role": "user",            // String ("user" or "admin")
  "avatarUrl": "uploads/avatar/dog.jpg", // String, URL
  "status": 1,               // Integer (1=Normal, 0=Banned). Banned users cannot login.
  "createTime": "..."        // String, DateTime
}
```

### 5.2 Music
```json
{
  "mid": 101,                // Integer, ID
  "title": "Song Title",     // String
  "artist": "Artist Name",   // String
  "album": "Album Name",     // String
  "duration": 240,           // Integer, Seconds (Info extracted from file)
  "fileUrl": "uploads/music/...",   // String, Relative Path. Prepend Base URL to access.
  "coverUrl": "uploads/cover/...",  // String, Cover Image URL
  "lyricUrl": "uploads/lyric/...",  // String, Lyric File URL
  "playCount": 0             // Integer
}
```

### 5.3 Playlist
```json
{
  "pid": 1,                  // Integer, ID
  "uid": 1,                  // Integer, Creator ID
  "name": "My List",         // String
  "description": "Desc",     // String
  "coverUrl": "uploads/cover/...",  // String, Optional cover
  "songCount": 5             // Integer
}
```

```json
{
  "openapi": "3.1.0",
  "info": {
    "title": "Music Player API",
    "description": "API for Music Player Application",
    "version": "1.0"
  },
  "servers": [
    {
      "url": "http://localhost:8080",
      "description": "Generated server url"
    }
  ],
  "security": [
    {
      "bearerAuth": []
    }
  ],
  "tags": [
    {
      "name": "Music Management",
      "description": "Endpoints for browsing, searching, uploading, and deleting music"
    },
    {
      "name": "User Management",
      "description": "Endpoints for user authentication and profile management"
    },
    {
      "name": "File Management",
      "description": "Endpoints for downloading and streaming files"
    },
    {
      "name": "Admin Management",
      "description": "Admin-only operations for system management"
    }
  ],
  "paths": {
    "/api/user/update": {
      "post": {
        "tags": [
          "User Management"
        ],
        "summary": "Update User Profile",
        "description": "Update user nickname or avatar",
        "operationId": "updateProfile",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          },
          {
            "name": "nickname",
            "in": "query",
            "description": "New Nickname",
            "required": false,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "avatarUrl",
            "in": "query",
            "description": "New Avatar URL",
            "required": false,
            "schema": {
              "type": "string"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/user/register": {
      "post": {
        "tags": [
          "User Management"
        ],
        "summary": "User Registration",
        "description": "Register a new user account",
        "operationId": "register",
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/RegisterRequest"
              }
            }
          },
          "required": true
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultUser"
                }
              }
            }
          }
        }
      }
    },
    "/api/user/login": {
      "post": {
        "tags": [
          "User Management"
        ],
        "summary": "User Login",
        "description": "Authenticate user and return JWT token",
        "operationId": "login",
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/LoginRequest"
              }
            }
          },
          "required": true
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/user/avatar": {
      "post": {
        "tags": [
          "User Management"
        ],
        "summary": "Upload Avatar",
        "description": "Upload user avatar and return access URL",
        "operationId": "uploadAvatar",
        "requestBody": {
          "content": {
            "multipart/form-data": {
              "schema": {
                "type": "object",
                "properties": {
                  "file": {
                    "type": "string",
                    "format": "binary",
                    "description": "Avatar File"
                  }
                },
                "required": [
                  "file"
                ]
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/removeSong": {
      "post": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "Remove Song from Playlist",
        "description": "Remove a song from a playlist",
        "operationId": "removeSong",
        "parameters": [
          {
            "name": "pid",
            "in": "query",
            "description": "Playlist ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          },
          {
            "name": "mid",
            "in": "query",
            "description": "Music ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          },
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/delete": {
      "post": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "Delete Playlist",
        "description": "Delete a playlist",
        "operationId": "delete",
        "parameters": [
          {
            "name": "pid",
            "in": "query",
            "description": "Playlist ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          },
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/create": {
      "post": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "Create Playlist",
        "description": "Create a new playlist with optional cover image",
        "operationId": "create",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          },
          {
            "name": "name",
            "in": "query",
            "description": "Playlist Name",
            "required": true,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "description",
            "in": "query",
            "description": "Description",
            "required": false,
            "schema": {
              "type": "string"
            }
          }
        ],
        "requestBody": {
          "content": {
            "multipart/form-data": {
              "schema": {
                "type": "object",
                "properties": {
                  "cover": {
                    "type": "string",
                    "format": "binary",
                    "description": "Cover Image"
                  }
                }
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultPlaylist"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/addSong": {
      "post": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "Add Song to Playlist",
        "description": "Add a song to a playlist",
        "operationId": "addSong",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "requestBody": {
          "content": {
            "application/json": {
              "schema": {
                "$ref": "#/components/schemas/PlaylistAddSongRequest"
              }
            }
          },
          "required": true
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/music/delete": {
      "post": {
        "tags": [
          "Music Management"
        ],
        "summary": "Delete Music (Admin)",
        "description": "Delete a song by ID (Admin only)",
        "operationId": "delete_1",
        "parameters": [
          {
            "name": "mid",
            "in": "query",
            "description": "Music ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/music/add": {
      "post": {
        "tags": [
          "Music Management"
        ],
        "summary": "Upload Music (Admin)",
        "description": "Upload a new song file, cover image, and lyric file (Admin only)",
        "operationId": "add",
        "parameters": [
          {
            "name": "title",
            "in": "query",
            "description": "Song Title",
            "required": true,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "artist",
            "in": "query",
            "description": "Artist Name",
            "required": true,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "album",
            "in": "query",
            "description": "Album Name",
            "required": false,
            "schema": {
              "type": "string"
            }
          }
        ],
        "requestBody": {
          "content": {
            "multipart/form-data": {
              "schema": {
                "type": "object",
                "properties": {
                  "file": {
                    "type": "string",
                    "format": "binary",
                    "description": "Audio File"
                  },
                  "cover": {
                    "type": "string",
                    "format": "binary",
                    "description": "Cover Image (Optional)"
                  },
                  "lyric": {
                    "type": "string",
                    "format": "binary",
                    "description": "Lyric File (Optional)"
                  }
                },
                "required": [
                  "file"
                ]
              }
            }
          }
        },
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultMusic"
                }
              }
            }
          }
        }
      }
    },
    "/api/admin/user/ban": {
      "post": {
        "tags": [
          "Admin Management"
        ],
        "summary": "Ban User",
        "description": "Ban a user account by User ID (Admin only)",
        "operationId": "banUser",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID to ban",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultString"
                }
              }
            }
          }
        }
      }
    },
    "/api/user/profile": {
      "get": {
        "tags": [
          "User Management"
        ],
        "summary": "Get User Profile",
        "description": "Get user profile details",
        "operationId": "getProfile",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultUser"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/my": {
      "get": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "My Playlists",
        "description": "Get playlists created by a user",
        "operationId": "my",
        "parameters": [
          {
            "name": "uid",
            "in": "query",
            "description": "User ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultListPlaylist"
                }
              }
            }
          }
        }
      }
    },
    "/api/playlist/detail": {
      "get": {
        "tags": [
          "Playlist Management"
        ],
        "summary": "Playlist Detail",
        "description": "Get detailed information of a playlist including songs",
        "operationId": "detail",
        "parameters": [
          {
            "name": "pid",
            "in": "query",
            "description": "Playlist ID",
            "required": true,
            "schema": {
              "type": "integer",
              "format": "int32"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultMapStringObject"
                }
              }
            }
          }
        }
      }
    },
    "/api/music/search": {
      "get": {
        "tags": [
          "Music Management"
        ],
        "summary": "Search Music",
        "description": "Search music by keyword, Search Type (title, artist, album)",
        "operationId": "search",
        "parameters": [
          {
            "name": "request",
            "in": "query",
            "required": true,
            "schema": {
              "$ref": "#/components/schemas/MusicSearchRequest"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultListMusic"
                }
              }
            }
          }
        }
      }
    },
    "/api/music/list": {
      "get": {
        "tags": [
          "Music Management"
        ],
        "summary": "List Music",
        "description": "Get a paginated list of all music",
        "operationId": "list",
        "parameters": [
          {
            "name": "page",
            "in": "query",
            "description": "Page number (1-based)",
            "required": false,
            "schema": {
              "type": "integer",
              "format": "int32",
              "default": 1
            },
            "example": 1
          },
          {
            "name": "size",
            "in": "query",
            "description": "Number of items per page",
            "required": false,
            "schema": {
              "type": "integer",
              "format": "int32",
              "default": 20
            },
            "example": 20
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "$ref": "#/components/schemas/ResultListMusic"
                }
              }
            }
          }
        }
      }
    },
    "/api/file/{type}/{fileName}": {
      "get": {
        "tags": [
          "File Management"
        ],
        "summary": "Get File",
        "description": "Download or stream file (supports Range requests for audio/video)",
        "operationId": "getFile",
        "parameters": [
          {
            "name": "type",
            "in": "path",
            "description": "File Type (music, cover, lyric, avatar)",
            "required": true,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "fileName",
            "in": "path",
            "description": "File Name",
            "required": true,
            "schema": {
              "type": "string"
            }
          },
          {
            "name": "headers",
            "in": "header",
            "required": true,
            "schema": {
              "$ref": "#/components/schemas/HttpHeaders"
            }
          }
        ],
        "responses": {
          "200": {
            "description": "OK",
            "content": {
              "*/*": {
                "schema": {
                  "type": "object"
                }
              }
            }
          }
        }
      }
    }
  },
  "components": {
    "schemas": {
      "ResultString": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "type": "string"
          }
        }
      },
      "RegisterRequest": {
        "type": "object",
        "description": "User Registration Request",
        "properties": {
          "username": {
            "type": "string",
            "description": "Username (Unique)",
            "example": "user1"
          },
          "password": {
            "type": "string",
            "description": "Password",
            "example": 123456
          },
          "nickname": {
            "type": "string",
            "description": "Nickname",
            "example": "Music Lover"
          }
        }
      },
      "ResultUser": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "$ref": "#/components/schemas/User"
          }
        }
      },
      "User": {
        "type": "object",
        "description": "User Entity",
        "properties": {
          "uid": {
            "type": "integer",
            "format": "int32",
            "description": "User ID",
            "example": 1
          },
          "username": {
            "type": "string",
            "description": "Username",
            "example": "user1"
          },
          "password": {
            "type": "string",
            "description": "Password (Encrypted)",
            "example": "********"
          },
          "nickname": {
            "type": "string",
            "description": "Nickname",
            "example": "Music Lover"
          },
          "role": {
            "type": "string",
            "description": "Role",
            "example": "user"
          },
          "avatarUrl": {
            "type": "string",
            "description": "Avatar URL",
            "example": "uploads/avatar/default.png"
          },
          "status": {
            "type": "integer",
            "format": "int32",
            "description": "Status (1: normal, 0: banned)",
            "example": 1
          },
          "createTime": {
            "type": "string",
            "format": "date-time",
            "description": "Create Time"
          }
        }
      },
      "LoginRequest": {
        "type": "object",
        "description": "User Login Request",
        "properties": {
          "username": {
            "type": "string",
            "description": "Username",
            "example": "user1"
          },
          "password": {
            "type": "string",
            "description": "Password",
            "example": 123456
          }
        }
      },
      "Playlist": {
        "type": "object",
        "description": "Playlist Entity",
        "properties": {
          "pid": {
            "type": "integer",
            "format": "int32",
            "description": "Playlist ID",
            "example": 1
          },
          "uid": {
            "type": "integer",
            "format": "int32",
            "description": "User ID",
            "example": 1
          },
          "name": {
            "type": "string",
            "description": "Playlist Name",
            "example": "My Favorites"
          },
          "description": {
            "type": "string",
            "description": "Description",
            "example": "Songs I like"
          },
          "coverUrl": {
            "type": "string",
            "description": "Cover URL",
            "example": "uploads/cover/cover.jpg"
          },
          "songCount": {
            "type": "integer",
            "format": "int32",
            "description": "Song Count",
            "example": 10
          }
        }
      },
      "ResultPlaylist": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "$ref": "#/components/schemas/Playlist"
          }
        }
      },
      "PlaylistAddSongRequest": {
        "type": "object",
        "description": "Add Song to Playlist Request",
        "properties": {
          "pid": {
            "type": "integer",
            "format": "int32",
            "description": "Playlist ID",
            "example": 1
          },
          "mid": {
            "type": "integer",
            "format": "int32",
            "description": "Music ID",
            "example": 10
          }
        }
      },
      "Music": {
        "type": "object",
        "description": "Music Entity",
        "properties": {
          "mid": {
            "type": "integer",
            "format": "int32",
            "description": "Music ID",
            "example": 1
          },
          "title": {
            "type": "string",
            "description": "Music Title",
            "example": "Nocturne"
          },
          "artist": {
            "type": "string",
            "description": "Artist",
            "example": "Jay Chou"
          },
          "album": {
            "type": "string",
            "description": "Album",
            "example": "November's Chopin"
          },
          "duration": {
            "type": "integer",
            "format": "int32",
            "description": "Duration (seconds)",
            "example": 240
          },
          "fileUrl": {
            "type": "string",
            "description": "File URL",
            "example": "uploads/music/nocturne.mp3"
          },
          "coverUrl": {
            "type": "string",
            "description": "Cover URL",
            "example": "uploads/cover/cover.jpg"
          },
          "lyricUrl": {
            "type": "string",
            "description": "Lyric URL",
            "example": "uploads/lyric/lyric.lrc"
          },
          "playCount": {
            "type": "integer",
            "format": "int32",
            "description": "Play Count",
            "example": 1000
          },
          "createTime": {
            "type": "string",
            "format": "date-time",
            "description": "Create Time"
          },
          "updateTime": {
            "type": "string",
            "format": "date-time",
            "description": "Update Time"
          }
        }
      },
      "ResultMusic": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "$ref": "#/components/schemas/Music"
          }
        }
      },
      "ResultListPlaylist": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/Playlist"
            }
          }
        }
      },
      "ResultMapStringObject": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "type": "object",
            "additionalProperties": {

            }
          }
        }
      },
      "MusicSearchRequest": {
        "type": "object",
        "description": "Music Search Request",
        "properties": {
          "keyword": {
            "type": "string",
            "description": "Search Keyword",
            "example": "Jay Chou"
          },
          "type": {
            "type": "string",
            "description": "Search Type (title, artist, album)",
            "example": "artist"
          }
        }
      },
      "ResultListMusic": {
        "type": "object",
        "properties": {
          "code": {
            "type": "integer",
            "format": "int64"
          },
          "message": {
            "type": "string"
          },
          "data": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/Music"
            }
          }
        }
      },
      "ContentDisposition": {
        "type": "object",
        "properties": {
          "type": {
            "type": "string"
          },
          "name": {
            "type": "string"
          },
          "filename": {
            "type": "string"
          },
          "charset": {
            "type": "string"
          },
          "inline": {
            "type": "boolean"
          },
          "attachment": {
            "type": "boolean"
          },
          "formData": {
            "type": "boolean"
          }
        }
      },
      "HttpHeaders": {
        "type": "object",
        "properties": {
          "empty": {
            "type": "boolean"
          },
          "location": {
            "type": "string",
            "format": "uri"
          },
          "host": {
            "type": "object",
            "properties": {
              "address": {
                "type": "object",
                "properties": {
                  "address": {
                    "type": "string",
                    "format": "byte"
                  },
                  "hostAddress": {
                    "type": "string"
                  },
                  "linkLocalAddress": {
                    "type": "boolean"
                  },
                  "hostName": {
                    "type": "string"
                  },
                  "multicastAddress": {
                    "type": "boolean"
                  },
                  "anyLocalAddress": {
                    "type": "boolean"
                  },
                  "loopbackAddress": {
                    "type": "boolean"
                  },
                  "siteLocalAddress": {
                    "type": "boolean"
                  },
                  "mcglobal": {
                    "type": "boolean"
                  },
                  "mcnodeLocal": {
                    "type": "boolean"
                  },
                  "mclinkLocal": {
                    "type": "boolean"
                  },
                  "mcsiteLocal": {
                    "type": "boolean"
                  },
                  "mcorgLocal": {
                    "type": "boolean"
                  },
                  "canonicalHostName": {
                    "type": "string"
                  }
                }
              },
              "port": {
                "type": "integer",
                "format": "int32"
              },
              "hostName": {
                "type": "string"
              },
              "unresolved": {
                "type": "boolean"
              },
              "hostString": {
                "type": "string"
              }
            }
          },
          "all": {
            "type": "object",
            "additionalProperties": {
              "type": "string"
            },
            "writeOnly": true
          },
          "lastModified": {
            "type": "integer",
            "format": "int64"
          },
          "date": {
            "type": "integer",
            "format": "int64"
          },
          "contentLength": {
            "type": "integer",
            "format": "int64"
          },
          "ifModifiedSince": {
            "type": "integer",
            "format": "int64"
          },
          "contentType": {
            "$ref": "#/components/schemas/MediaType"
          },
          "origin": {
            "type": "string"
          },
          "connection": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "range": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/HttpRange"
            }
          },
          "contentDisposition": {
            "$ref": "#/components/schemas/ContentDisposition"
          },
          "acceptCharset": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "cacheControl": {
            "type": "string"
          },
          "contentLanguage": {
            "type": "string"
          },
          "etag": {
            "type": "string"
          },
          "acceptLanguage": {
            "type": "array",
            "items": {
              "type": "object",
              "properties": {
                "range": {
                  "type": "string"
                },
                "weight": {
                  "type": "number",
                  "format": "double"
                }
              }
            }
          },
          "basicAuth": {
            "type": "string",
            "writeOnly": true
          },
          "acceptLanguageAsLocales": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "ifNoneMatch": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "ifUnmodifiedSince": {
            "type": "integer",
            "format": "int64"
          },
          "accessControlMaxAge": {
            "type": "integer",
            "format": "int64"
          },
          "acceptPatch": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/MediaType"
            }
          },
          "bearerAuth": {
            "type": "string",
            "writeOnly": true
          },
          "pragma": {
            "type": "string"
          },
          "upgrade": {
            "type": "string"
          },
          "vary": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "allow": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/HttpMethod"
            },
            "uniqueItems": true
          },
          "accept": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/MediaType"
            }
          },
          "expires": {
            "type": "integer",
            "format": "int64"
          },
          "ifMatch": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "accessControlRequestHeaders": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "accessControlAllowMethods": {
            "type": "array",
            "items": {
              "$ref": "#/components/schemas/HttpMethod"
            }
          },
          "accessControlAllowCredentials": {
            "type": "boolean"
          },
          "accessControlExposeHeaders": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "accessControlAllowHeaders": {
            "type": "array",
            "items": {
              "type": "string"
            }
          },
          "accessControlRequestMethod": {
            "$ref": "#/components/schemas/HttpMethod"
          },
          "accessControlAllowOrigin": {
            "type": "string"
          }
        }
      },
      "HttpMethod": {

      },
      "HttpRange": {

      },
      "MediaType": {
        "type": "object",
        "properties": {
          "type": {
            "type": "string"
          },
          "subtype": {
            "type": "string"
          },
          "parameters": {
            "type": "object",
            "additionalProperties": {
              "type": "string"
            }
          },
          "qualityValue": {
            "type": "number",
            "format": "double"
          },
          "charset": {
            "type": "string"
          },
          "wildcardType": {
            "type": "boolean"
          },
          "subtypeSuffix": {
            "type": "string"
          },
          "wildcardSubtype": {
            "type": "boolean"
          },
          "concrete": {
            "type": "boolean"
          }
        }
      }
    },
    "securitySchemes": {
      "bearerAuth": {
        "type": "http",
        "scheme": "bearer",
        "bearerFormat": "JWT"
      }
    }
  }
}
```