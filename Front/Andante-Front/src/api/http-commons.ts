/* eslint-disable import/no-cycle */
import axios from "axios";
import { getCookie } from "@/lib/utils/cookie";
import { refreshTokenAPI } from "./auth";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";
import { getUserProfileAPI } from "./user";
import { UserHeaderAPIResponse } from "@/types/MyPage";

const localAxios = axios.create({
	baseURL: `${import.meta.env.VITE_API_URI}/api/`,
	withCredentials: true, // ✅ 서버에서 쿠키 포함 요청 허용
	headers: {
		"Content-Type": "application/json;charset=utf-8",
	},
});

// ✅ 요청 인터셉터 추가: JWT 토큰을 Authorization 헤더에 자동 추가
localAxios.interceptors.request.use(
	(config) => {
		const token = getCookie("jwtToken");
		if (token) {
			const newConfig = { ...config };
			/* eslint-disable no-param-reassign */
			config.headers.Authorization = `Bearer ${token}`;
		}
		return config;
	},
	(error) => Promise.reject(error),
);

// ✅ 응답 인터셉터: refresh token 만료(REFRESH_TOKEN_EXPIRED) 에러 감지 후 JWT 재발급 및 원래 요청 재시도
localAxios.interceptors.response.use(
	(response) => response,
	async (error) => {
        // 에러 상세 정보 출력
        console.error('Request failed:', {
            config: error.config,
            status: error?.response?.status,
            data: error?.response?.data,
            headers: error?.response?.headers
        });

		const originalRequest = error.config;
		// _retry 플래그를 사용해 재시도 루프 방지
		/* eslint-disable no-underscore-dangle */
		if (
			error.response &&
			error.response.status === 401 &&
			error.response.data &&
			error.response.data.name === "JWT_TOKEN_EXPIRED" &&
			!originalRequest._retry
		) {
			originalRequest._retry = true;
			try {
				// refresh token은 이미 쿠키에 있으므로, 별도 body 없이 API 호출 (POST 방식)
				const newTokenData = await refreshTokenAPI();
				const { setToken } = useAuthStore.getState();
				const { setUser } = useUserStore.getState();

				const newToken = newTokenData.jwtToken;

				// 새로운 토큰을 저장 (쿠키나 zustand 등)
				setToken(newToken);

				// axios 기본 헤더 업데이트
				localAxios.defaults.headers.common.Authorization = `Bearer ${newToken}`;
				originalRequest.headers.Authorization = `Bearer ${newToken}`;

				// 사용자 프로필 갱신 (선택 사항)
				const userProfile: UserHeaderAPIResponse = await getUserProfileAPI();
				setUser(userProfile);

				// 원래 요청 재시도
				return await localAxios.request(originalRequest);
			} catch (refreshError) {
				return Promise.reject(refreshError);
			}
		}
		return Promise.reject(error);
	},
);

export default localAxios;
