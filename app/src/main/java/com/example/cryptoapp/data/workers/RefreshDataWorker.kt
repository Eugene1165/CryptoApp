package com.example.cryptoapp.data.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import com.example.cryptoapp.data.database.AppDatabase
import com.example.cryptoapp.data.mapper.CoinMapper
import com.example.cryptoapp.data.network.ApiFactory
import com.example.cryptoapp.data.network.ApiFactory.apiService
import kotlinx.coroutines.delay

class RefreshDataWorker(
    context: Context,
    workerParameters: WorkerParameters,
    coinInfoDao: AppDatabase,
    apiService: ApiFactory,
    mapper: CoinMapper
) : CoroutineWorker(context, workerParameters) {
    val mapper = CoinMapper()


    override suspend fun doWork(): Result {
        while (true) {
            try {//получаем список из 50 попуялрных криптовалют
                val topCoins = apiService.getTopCoinsInfo(limit = 50)
                //после загрузки необходимо преобразовать коллекцию имен в строку
                val fSyms = mapper.mapNamesListToString(topCoins)
                //получаем полный прайс лист .Он вернет объект coinInfoJsonContainerDto
                val jsonContainer = apiService.getFullPriceList(fSyms = fSyms)
                //преобразуем jsonContainer в коллекцию объектов
                val coinInfoDtoList = mapper.mapJsonContainerToListCoinInfo(jsonContainer)
                //на данный момент у нас полностью загружен список со всеми монетами в виде коллекции.
                //нам необходимо преобразовать в коллекцию объекто в бд и положить их в базу

                val dbModelList = coinInfoDtoList.map {
                    mapper.mapDtoToDbModel(it)
                }
                //кладем в бд
                coinInfoDao.insertPriceList(dbModelList)
            } catch (e: Exception) {
                TODO("Not yet implemented")
            }
            delay(10000)
        }
    }

    companion object {
        const val NAME = "RefreshDataWorker"

        fun makeRequest(): OneTimeWorkRequest {
            return OneTimeWorkRequestBuilder<RefreshDataWorker>().build()
        }

    }
}