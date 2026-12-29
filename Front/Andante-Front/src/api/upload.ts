/* eslint-disable no-promise-executor-return */
import axios from "axios";
import {
	PostCreateRequestDTO,
	PostCreateResponseDTO,
	PresignedUrlAPIResponse,
	PresignedUrlRequest,
	SimilarityRequestDTO,
} from "@/types/commons/Upload.ts";
import localAxios from "@/api/http-commons.ts";

export const getPresignedUrlAPI = async (
	data: PresignedUrlRequest,
): Promise<PresignedUrlAPIResponse> => {
	const response = await localAxios.post<PresignedUrlAPIResponse>(
		"upload/presigned-url",
		data,
	);
	return response.data;
};

export const uploadFileToS3 = async (file: File, presignedUrl: string) => {
	await axios.put(presignedUrl, file, {
		headers: {
			"Content-Type": file.type,
		},
	});
};

export const getSimilaritiesAPI = async (
	challengeId: string,
	requestData: SimilarityRequestDTO,
): Promise<void> =>
	localAxios.post(`/challenges/${challengeId}/similarity`, requestData);

export const setupSimilarityEventSource = (
	correlationId: string,
): EventSource =>
	new EventSource(
		`${
			import.meta.env.VITE_API_URI
		}/api/challenges/similarity-result/subscribe?correlationId=${correlationId}`,
	);

export const createPostAPI = async (
	postData: PostCreateRequestDTO,
): Promise<PostCreateResponseDTO> => {
	const response = await localAxios.post("/posts", postData);
	return response.data;
};
