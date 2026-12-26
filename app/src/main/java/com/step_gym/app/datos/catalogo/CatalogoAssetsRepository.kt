package com.step_gym.app.datos.catalogo

import android.content.Context
import com.step_gym.dominio.contrato.CatalogoRepository
import com.step_gym.dominio.modelo.Catalogo
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lee el catálogo incluido en la app una sola vez. */
@Singleton
class CatalogoAssetsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CatalogoRepository {
    private val turno = Mutex()
    private var leido: Catalogo? = null

    override suspend fun catalogo(): Catalogo = turno.withLock {
        leido ?: withContext(Dispatchers.IO) {
            context.assets.open("catalogo.json").bufferedReader().use { leerCatalogo(it.readText()) }
        }.also { leido = it }
    }
}
