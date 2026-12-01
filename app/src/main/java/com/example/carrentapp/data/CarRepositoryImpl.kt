package com.example.carrentapp.data

import com.example.carrentapp.data.model.toCar
import com.example.carrentapp.data.util.runCatchingCancellable
import com.example.carrentapp.domain.model.Car
import com.example.carrentapp.domain.repository.CarRepository
import com.google.firebase.firestore.FirebaseFirestore
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class CarRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : CarRepository {

    private fun availableCars() =
        firestore.collection("cars").whereEqualTo("isAvailable", true)

    override suspend fun getAvailableCars(): Result<List<Car>> = runCatchingCancellable {
        availableCars().get().await().documents.mapNotNull { it.toCar() }
    }

    override fun getAvailableCarsRx(): Single<List<Car>> = Single.create { emitter ->
        availableCars().get()
            .addOnSuccessListener { snapshot ->
                if (!emitter.isDisposed) emitter.onSuccess(snapshot.documents.mapNotNull { it.toCar() })
            }
            .addOnFailureListener { error ->
                if (!emitter.isDisposed) emitter.onError(error)
            }
    }

    override suspend fun setCarAvailability(carId: String, isAvailable: Boolean): Result<Unit> =
        runCatchingCancellable {
            if (carId.isEmpty()) return@runCatchingCancellable
            firestore.collection("cars").document(carId)
                .update("isAvailable", isAvailable)
                .await()
        }
}
