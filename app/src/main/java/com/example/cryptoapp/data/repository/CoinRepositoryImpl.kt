package com.example.cryptoapp.data.repository

import android.app.Application

import androidx.lifecycle.LiveData

import androidx.lifecycle.map
import com.example.cryptoapp.data.database.AppDatabase
import com.example.cryptoapp.data.mapper.CoinMapper
import com.example.cryptoapp.data.network.ApiFactory

import com.example.cryptoapp.domain.CoinInfo
import com.example.cryptoapp.domain.CoinRepository
import kotlinx.coroutines.delay

class CoinRepositoryImpl(
    private val application: Application
) : CoinRepository {

    private val coinInfoDao = AppDatabase.getInstance(application).coinPriceInfoDao()
    private val apiService = ApiFactory.apiService

    private val mapper = CoinMapper()

    override fun getCoinInfoList(): LiveData<List<CoinInfo>> {
        return coinInfoDao.getPriceList().map { list ->
            list.map { mapper.mapDbModelToEntity(it) }
        }
    }


    override fun getCoinInfo(fromSymbol: String): LiveData<CoinInfo> {
        return coinInfoDao.getPriceInfoAboutCoin(fromSymbol).map { dbModel ->
            mapper.mapDbModelToEntity(dbModel)
        }
    }

    override suspend fun loadData() {
        //тк мы делаем загрузку каждые 10 сек то добавим её
        while (true){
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
}