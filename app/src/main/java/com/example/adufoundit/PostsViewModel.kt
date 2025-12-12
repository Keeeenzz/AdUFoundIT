package com.example.adufoundit

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class PostsViewModel : ViewModel() {

    private val _posts = MutableLiveData<List<Post>>(emptyList())
    val posts: LiveData<List<Post>> = _posts

    private val currentPosts = mutableListOf<Post>()

    fun addPost(post: Post) {
        currentPosts.add(0, post)
        _posts.value = currentPosts.toList() // Update LiveData by creating a new list
    }

    fun updatePost(updatedPost: Post) {
        val index = currentPosts.indexOfFirst { it.postId == updatedPost.postId }
        if (index != -1) {
            currentPosts[index] = updatedPost
            _posts.value = currentPosts.toList() // Update LiveData
        }
    }

    fun deletePost(postId: String) {
        currentPosts.removeAll { it.postId == postId }
        _posts.value = currentPosts.toList() // Update LiveData
    }

    fun getPosts(): List<Post> {
        return currentPosts.toList()
    }
}
