package com.example.lib.core.repository.api

import com.example.lib.core.repository.ResponseSingleData
import com.example.lib.core.repository.data.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

/**   
 * 包名称： com.example.xiwangnotepad.repository.api
 * 类名称：PersonalAPI
 * 类描述：TODO
 * 创建人：韦西波
 * 创建时间：2026-05-01 13:39
 *
 */

interface LoginAPI {
   @POST("/login")
   fun postData(@Body data: LoginModel): Call<ResponseSingleData<LoginDTO>>
}
interface RegisterAPI{
    @POST("/register")
    fun postData(@Body data: RegisterModel): Call<ResponseSingleData<RegisterDTO>>
}


