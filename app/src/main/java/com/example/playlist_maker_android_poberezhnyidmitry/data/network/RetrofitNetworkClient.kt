package com.example.playlist_maker_android_poberezhnyidmitry.data.network

import com.example.playlist_maker_android_poberezhnyidmitry.data.NetworkClient
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.BaseResponse
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchRequest
import com.example.playlist_maker_android_poberezhnyidmitry.data.dto.TracksSearchResponse
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

class RetrofitNetworkClient(
    private val api: ITunesApiService,
) : NetworkClient {

    override suspend fun doRequest(dto: Any): BaseResponse {
        return try {
            when (dto) {
                is TracksSearchRequest -> api.searchTracks(query = dto.expression).apply {
                    resultCode = 200
                }

                else -> BaseResponse().apply {
                    resultCode = 400
                    errorMessage = "Invalid request type"
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            BaseResponse().apply {
                resultCode = e.code()
                errorMessage = e.message().orEmpty()
            }
        } catch (e: IOException) {
            BaseResponse().apply {
                resultCode = -1
                errorMessage = e.message.orEmpty()
            }
        } catch (e: Exception) {
            BaseResponse().apply {
                resultCode = -2
                errorMessage = e.message.orEmpty()
            }
        }
    }
}
