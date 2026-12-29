import localAxios from "./http-commons";
import { OauthLoginResponse } from "@/types/auth";
import { ErrorResponse } from "@/types/commons/error";

export const kakaoLoginAPI = async (
	code: string,
): Promise<OauthLoginResponse> => {
	const response = await localAxios.get<OauthLoginResponse>(
		`auth/login/kakao?code=${code}`,
	);
	return response.data;
};

export const NaverLoginAPI = async ({
	code,
	state,
}: {
	code: string;
	state: string;
}): Promise<OauthLoginResponse> => {
	const response = await localAxios.get<OauthLoginResponse>(
		`auth/login/naver?code=${code}&state=${state}`,
	);
	return response.data;
};

export const logoutAPI = async (): Promise<void> => {
	try {
		await localAxios.post<void>("auth/logout");
	} catch (error: unknown) {
		throw new Error("로그아웃 실패");
	}
};

export const refreshTokenAPI = async (): Promise<OauthLoginResponse> => {
	const response = await localAxios.post<OauthLoginResponse>("auth/reissue");
	return response.data;
};
