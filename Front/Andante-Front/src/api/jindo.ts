import {
	JindoResponse,
	JindoStatisticProps,
	UserBadgePros,
	UserExpsProps,
} from "@/types/Jindo";
import localAxios from "./http-commons";

export const GetMyExpRecord = async (): Promise<UserExpsProps> => {
	const response = await localAxios.get(`/users/me/rewards/exps`);
	return response.data;
};

export const GetMyBadgeRecord = async (): Promise<UserBadgePros> => {
	const response = await localAxios.get(`/users/me/rewards/badges`);
	return response.data;
};

export const GetMyjindoList = async (
	userId: number,
	startDate: Date,
	endDate: Date,
): Promise<JindoResponse> => {
	const formatToLocalISOString = (date: Date) =>
		date.toISOString().split("Z")[0];

	if (startDate.getTime() > endDate.getTime()) {
		throw new Error("올바른 날짜 범위를 선택하세요");
	}
	const response = await localAxios.get(`/streaks/${userId}`, {
		params: {
			startDate: formatToLocalISOString(startDate),
			endDate: formatToLocalISOString(endDate),
		},
	});

	return response.data;
};

export const GetJindoStatisticRecord = async (
	userId: number,
	startDate: Date,
	endDate: Date,
): Promise<JindoStatisticProps[]> => {
	const formatToLocalISOString = (date: Date) =>
		date.toISOString().split("Z")[0];

	if (startDate.getTime() > endDate.getTime()) {
		throw new Error("올바른 날짜 범위를 선택하세요");
	}

	const response = await localAxios.get(`streaks/${userId}/statistics`, {
		params: {
			startDate: formatToLocalISOString(startDate),
			endDate: formatToLocalISOString(endDate),
		},
	});
	return response.data;
};
