package com.example.project_readeck.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ReadeckApi {

    @GET("api/bookmarks")
    suspend fun getBookmarks(
        @Query("is_archived") isArchived: Boolean,
        @Query("search") search: String? = null,
        @Query("sort") sort: String? = null
    ): List<Bookmark>

    @POST("api/bookmarks")
    suspend fun createBookmark(@Body request: BookmarkCreateRequest): Response<Bookmark>

    @PATCH("api/bookmarks/{id}")
    suspend fun updateBookmark(@Path("id") id: String, @Body request: BookmarkUpdateRequest): Bookmark

    @GET("api/bookmarks/{id}")
    suspend fun getBookmarkDetails(@Path("id") id: String): Bookmark

    @GET("api/bookmarks/{id}/article")
    suspend fun getBookmarkArticle(@Path("id") id: String): String

    @GET("api/bookmarks/annotations")
    suspend fun getAnnotations(): List<Annotation>

    @GET("api/bookmarks/{id}/annotations")
    suspend fun getBookmarkAnnotations(@Path("id") id: String): List<Annotation>

    @POST("api/bookmarks/{id}/annotations")
    suspend fun createAnnotation(@Path("id") id: String, @Body request: AnnotationRequest): Annotation

    @DELETE("api/bookmarks/{id}/annotations/{annotationId}")
    suspend fun deleteAnnotation(@Path("id") id: String, @Path("annotationId") annotationId: String): Response<Unit>

    @GET("api/bookmarks/{id}/share/link")
    suspend fun getShareLink(@Path("id") id: String): BookmarkShareLink

    @DELETE("api/bookmarks/{id}")
    suspend fun deleteBookmark(@Path("id") id: String): Response<Unit>
}
