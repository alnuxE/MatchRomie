package com.example.proyecto.Repository

import com.example.proyecto.Model.DepartamentoModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class DepartamentoRepository {

    private val depCollection =
        FirebaseFirestore.getInstance().collection("departamentos")

    suspend fun getAllDepartamentos(): Result<List<DepartamentoModel>> {
        return try {
            val snapshot = depCollection.get().await()

            val departamentos = snapshot.documents.mapNotNull { document ->
                document.toObject(DepartamentoModel::class.java)
            }

            Result.success(departamentos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveDepartamento(
        dep: DepartamentoModel,
        userId: String?
    ): Result<DepartamentoModel> {
        return try {
            val newDocRef = depCollection.document()
            val depToSave = dep.copy(
                id = newDocRef.id,
                userId = userId
            )
            newDocRef.set(depToSave).await()
            Result.success(depToSave)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Dentro de DepartamentoRepository.kt

    suspend fun getDepartamentoById(id: String): Result<DepartamentoModel?> {
        return try {
            val document = depCollection.document(id).get().await()
            val departamento = document.toObject(DepartamentoModel::class.java)
            Result.success(departamento)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
