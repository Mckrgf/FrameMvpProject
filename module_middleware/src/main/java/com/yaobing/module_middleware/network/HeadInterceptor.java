package com.yaobing.module_middleware.network;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * @author : yaobing
 * @date : 2020/10/29 9:44
 * @desc :
 */
public class HeadInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        HttpUrl url = chain.request().url();
        // GitHub 强制 https：baseUrl 拼的是 http://，会被 307 重定向到 https，
        // 而 OkHttp 重定向时会丢弃 Authorization 头，导致认证失效。这里直接改 scheme 绕开重定向。
        if(url.host() != null && url.host().contains("github.com") && "http".equals(url.scheme())){
            HttpUrl httpsUrl = url.newBuilder().scheme("https").build();
            return chain.proceed(chain.request().newBuilder().url(httpsUrl).build());
        }
        if(url.encodedPath().contains("/cas/mobile/logon") /*|| url.encodedPath().contains("/cas/logout")*/){
            return chain.proceed(chain.request());
        }

        if(url.encodedPath().contains("/services/public/") ){
            return chain.proceed(chain.request().newBuilder()
                    .addHeader("USER_AGENT", "Linux; U; Android")
                    .addHeader("Accept", "application/json")
                    .addHeader("Content-Type", "application/json")
                    .build());
        }

        return chain.proceed(chain.request().newBuilder()
//                .addHeader("Cookie", BaseApp.getCooki())
//                .addHeader("Authorization", BaseApp.getAuthorization())
                .addHeader("USER_AGENT", "Linux; U; Android")
                .addHeader("Content-Type", "application/json;text/plain")
                .build());
    }
}
