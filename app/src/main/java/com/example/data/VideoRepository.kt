package com.example.data

import kotlinx.coroutines.flow.Flow

class VideoRepository(private val dao: VideoProjectDao) {
    val allProjects: Flow<List<VideoProjectEntity>> = dao.getAllProjects()

    suspend fun getProjectById(id: Long): VideoProjectEntity? = dao.getProjectById(id)

    suspend fun insertProject(project: VideoProjectEntity): Long = dao.insertProject(project)

    suspend fun updateProject(project: VideoProjectEntity) = dao.updateProject(project)

    suspend fun deleteProject(project: VideoProjectEntity) = dao.deleteProject(project)
}
