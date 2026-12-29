import { useMutation } from "@tanstack/react-query";
import { useState } from "react";
import { useNavigate } from "react-router";
import { FeedUploadCompleteBox } from "@/components/Feed";
import { ShareBox, UploadIdleBox } from "@/components/commons";
import ChallengeSuggestionPrompt from "../../components/Feed/ChallengeSuggestionPrompt.tsx";
import {
	createPostAPI,
	getPresignedUrlAPI,
	uploadFileToS3,
} from "@/api/upload.ts";
import { toast } from "@/hooks/use-toast.ts";
import {
	PostCreateRequestDTO,
	PresignedUrlRequest,
} from "@/types/commons/Upload.ts";
import { Link } from "react-router-dom";

type UploadStatus = "idle" | "complete";

export default function FeedUpload() {
	const [uploadStatus, setUploadStatus] = useState<UploadStatus>("idle");
	const [selectedFile, setSelectedFile] = useState<File | null>(null);
	const navigate = useNavigate();

	const presignedUrlMutation = useMutation({
		mutationFn: (data: PresignedUrlRequest) => getPresignedUrlAPI(data),
		onError: (error) => {
			console.error("Failed to get presigned URL:", error);
			setUploadStatus("idle");
			toast({
				title: "업로드 실패",
				description: "파일 업로드에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		},
	});

	// 파일 선택 핸들러
	const handleFileSelect = (file: File) => {
		setSelectedFile(file);
		setUploadStatus("complete");
	};

	// 파일 변경 핸들러
	const handleFileChange = (file: File) => {
		setSelectedFile(file);
	};

	// S3 업로드 함수
	const uploadToS3 = async (file: File) => {
		try {
			const presignedUrlResponse = await presignedUrlMutation.mutateAsync({
				contentType: file.type,
				contentLength: file.size,
			});

			if (!presignedUrlResponse.presignedUrl) {
				throw new Error("Presigned URL 생성 실패");
			}

			await uploadFileToS3(file, presignedUrlResponse.presignedUrl);
			setUploadStatus("complete");

			if (!presignedUrlResponse.fileUrl) {
				throw new Error("파일 URL이 반환되지 않음");
			}

			return presignedUrlResponse.fileUrl;
		} catch (error) {
			console.error("Upload failed:", error);
			throw error;
		}
	};

	const handleShare = async (content: string, visibility: boolean) => {
		if (!selectedFile) {
			toast({
				title: "파일 없음",
				description: "업로드할 파일을 선택해주세요.",
				variant: "destructive",
			});
			return;
		}

		try {
			// S3에 파일 업로드
			const fileUrl = await uploadToS3(selectedFile);

			const postData: PostCreateRequestDTO = {
				videoUrl: fileUrl,
				posterUrl: "sdf",
				content,
				visibility,
			};

			const post = await createPostAPI(postData);

			toast({
				title: "공유 성공",
				description: "게시글이 성공적으로 작성되었습니다.",
				variant: "success",
			});
			navigate(`/feed/${post.postId}`);
		} catch (error) {
			console.error("Failed to create post:", error);
			setUploadStatus("idle");
			toast({
				title: "공유 실패",
				description: "게시글 작성에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		}
	};

	return (
		<div className="px-5 mt-5 space-y-6 w-full max-w-[600px]">
			{/* 업로드 박스 */}
			{uploadStatus === "idle" ? (
				<UploadIdleBox onFileSelect={handleFileSelect} />
			) : (
				<FeedUploadCompleteBox
					file={selectedFile}
					onFileChange={handleFileChange}
					status={uploadStatus}
				/>
			)}

			<div className="space-y-2 text-sm font-semibold">
				{/* 챌린지 참여 유도 */}
				{/* <ChallengeSuggestionPrompt text="사용자님이 올린 노래가 현재 주간 챌린지예요"/> */}
				{/* <ChallengeSuggestionPrompt text="현재 1,755명 참가 중인 챌린지가 있어요"/> */}
				<Link to="/challenge">
					<ChallengeSuggestionPrompt text="💎 챌린지에 참여해 최대 800 exp를 얻어보세요" />
				</Link>

				{/* 공유 박스 */}
				<ShareBox isChallenge={false} onShare={handleShare} />
			</div>
		</div>
	);
}
