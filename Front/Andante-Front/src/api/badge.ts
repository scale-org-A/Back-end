import { BadgeDetailAPIResponse, BadgeListAPIResponse } from "@/types/Badge.ts";
import localAxios from "@/api/http-commons.ts";

export const getBadgeListAPI = async (): Promise<BadgeListAPIResponse> => {
	const response = await localAxios.get<BadgeListAPIResponse>("badges");
	return response.data;
};

export const getBadgeDetail = async (
	id: string | number,
): Promise<BadgeDetailAPIResponse> => {
	const badgeId = typeof id === "string" ? parseInt(id, 10) : id;
	const response = await localAxios.get<BadgeDetailAPIResponse>(
		`badges/${badgeId}`,
	);
	return response.data;
};
