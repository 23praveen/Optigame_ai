package com.example.bootstrap.data.repository

import com.example.bootstrap.data.local.dao.SampleDao
import com.example.bootstrap.data.local.entity.SampleEntity
import com.example.bootstrap.data.remote.api.SampleApi
import com.example.bootstrap.domain.model.SampleMessage
import com.example.bootstrap.domain.repository.SampleRepository
import com.example.bootstrap.di.IoDispatcher
import com.example.bootstrap.ml.TensorFlowLiteAnalyzer
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class SampleRepositoryImpl @Inject constructor(
    private val sampleDao: SampleDao,
    private val sampleApi: SampleApi,
    private val analyzer: TensorFlowLiteAnalyzer,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SampleRepository {

    override fun observeWelcomeMessage(): Flow<SampleMessage> {
        return sampleDao.observeMessage()
            .map { entity ->
                val content = entity?.content ?: analyzer.defaultMessage()
                SampleMessage(
                    value = content,
                    insight = analyzer.describeModel(content)
                )
            }
            .distinctUntilChanged()
            .flowOn(ioDispatcher)
    }

    override suspend fun refreshWelcomeMessage() {
        withContext(ioDispatcher) {
            val message = runCatching { sampleApi.fetchMessage().message }
                .getOrElse { analyzer.defaultMessage() }
            sampleDao.upsert(SampleEntity(content = message))
        }
    }
}
