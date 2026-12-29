import {useLocation, useNavigate} from "react-router-dom";
import {useParams} from "react-router";
import {useState} from "react";
import {useMutation} from "@tanstack/react-query";
import {
	ChallengeHeader,
	ChallengeRewards,
	ChallengeSimilarityResult,
	ChallengeUploadCompleteBox,
	ChallengeUploadLoadingBox,
} from "@/components/Challenge";
import {Button} from "@/components/ui/button.tsx";
import {ShareBox, UploadIdleBox} from "@/components/commons";
import {ChallengeDetailAPIResponse} from "@/types/Challenge.ts";
import useAuthStore from "@/lib/store/authStore.ts";
import {toast, useToast} from "@/hooks/use-toast.ts";
import useChallengeLike from "@/hooks/useChallengeLike.ts";
import {
	createPostAPI,
	getPresignedUrlAPI,
	getSimilaritiesAPI,
	setupSimilarityEventSource,
	uploadFileToS3
} from "@/api/upload.ts";
import {PresignedUrlRequest, SimilarityRequestDTO, SimilarityResponseDTO} from "@/types/commons/Upload.ts";
import useUserStore from "@/lib/store/userStore.ts";

type UploadStatus = "idle" | "loading" | "complete";

export default function ChallengeUpload() {
	const [uploadStatus, setUploadStatus] = useState<UploadStatus>("idle");
	const [similarityResult, setSimilarityResult] =
		useState<SimilarityResponseDTO | null>(null);

	const { challengeId } = useParams<{ challengeId: string }>();
	const { user } = useUserStore();
	const { token } = useAuthStore();
	const { toast } = useToast();
	const location = useLocation();
	const navigate = useNavigate();
	const challengeDetailData = location.state
		?.challengeDetailData as ChallengeDetailAPIResponse;
	const { mutate: likeChallenge } = useChallengeLike(challengeId);

	const presignedUrlMutation = useMutation({
		mutationFn: (data: PresignedUrlRequest) => getPresignedUrlAPI(data),
		onError: (error) => {
			console.error('Failed to get presigned URL:', error);
			setUploadStatus('idle');
			toast({
				title: "업로드 실패",
				description: "파일 업로드에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		}
	});

	const similarityMutation = useMutation({
		mutationFn: (data: SimilarityRequestDTO) =>
			getSimilaritiesAPI(challengeId!, data),
		onError: (error) => {
			console.error("Failed to get similarity:", error);
			setUploadStatus("idle");
			toast({
				title: "유사도 분석 실패",
				description: "유사도 분석에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		},
	});

	const handleFileUpload = async (file: File) => {
		try {
			setUploadStatus('loading');

			// 파일 크기 검증 (500MB)
			if (file.size > 500 * 1024 * 1024) {
				throw new Error("파일 크기는 500MB를 초과할 수 없습니다.");
			}

			// 파일 형식 검증
			if (!file.type.startsWith('video/')) {
				throw new Error("비디오 파일만 업로드 가능합니다.");
			}

			// 1. 스프링으로 presigned URL 요청
			const presignedUrlResponse = await presignedUrlMutation.mutateAsync({
				contentType: file.type,
				contentLength: file.size
			});

			// 2. presigned URL로 파일 업로드
			if (presignedUrlResponse.presignedUrl) {
				await uploadFileToS3(file, presignedUrlResponse.presignedUrl);

				// 3. SSE 연결 설정
				const correlationId = crypto.randomUUID();
				const eventSource = setupSimilarityEventSource(correlationId);

				eventSource.onmessage = (event) => {
					const result = JSON.parse(event.data) as SimilarityResponseDTO;

					if (result.status === "error") {
						toast({
							title: "분석 실패",
							description: result.error || "유사도 분석에 실패했습니다.",
							variant: "destructive",
						});
						setUploadStatus("idle");
						eventSource.close();
						return;
					}

					setSimilarityResult(result);
					setUploadStatus("complete");
					eventSource.close();
				};

				eventSource.onerror = (error) => {
					console.error("SSE Error:", error);
					eventSource.close();
					setUploadStatus("idle");
					toast({
						title: "분석 실패",
						description: "유사도 분석 중 오류가 발생했습니다. 다시 시도해주세요.",
						variant: "destructive",
					});
				};

				// 4. 유사도 검사 요청
				await similarityMutation.mutateAsync({
					correlationId,
					videoUrl: presignedUrlResponse.fileUrl,
				});
			}
		} catch (error) {
			console.error("Upload failed:", error);
			setUploadStatus("idle");
			toast({
				title: "업로드 실패",
				description: error instanceof Error ? error.message : "파일 업로드에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		}
	};

	const handleShare = async (content: string, visibility: boolean) => {
		try {
			if (!similarityResult) return;

			const postData = {
				recordId: similarityResult.recordId,
				songId: challengeDetailData.song.songId,
				instrumentId: challengeDetailData.song.instrumentId,
				similarity: similarityResult.result,
				videoUrl: similarityResult.videoUrl,
				posterUrl: "dd",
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
			toast({
				title: "공유 실패",
				description: "게시글 작성에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		}
	};

	// challengeDetailData가 없으면 이전 페이지로 리다이렉트
	if (!challengeDetailData) {
		navigate(-1);
		return null;
	}

	const handleGoBack = () => {
		navigate(-1);
	};

	const handleGoLoginPage = () => {
		navigate("/auth/login");
	};

	return (
		<div className="flex flex-col gap-6 w-full max-w-[600px] mx-auto">
			<ChallengeHeader
				challengeId={challengeDetailData.challengeId}
				challengeTitle={challengeDetailData.challengeTitle}
				composerName={challengeDetailData.song.composerName}
				level={challengeDetailData.song.level}
				moods={challengeDetailData.song.moods}
				likes={challengeDetailData.likes}
				isLiked={challengeDetailData.isLiked}
				runtime={challengeDetailData.song.runtime}
				challengeImgUrl={challengeDetailData.challengeImgUrl}
				onLike={() => {
					if (token) {
						likeChallenge();
					} else {
						toast({
							title: "좋아요 실패",
							description: "로그인 후 이용해주시기 바랍니다.",
							variant: "success",
							action: (
								<Button variant="link" onClick={handleGoLoginPage}>
									로그인
								</Button>
							),
						});
					}
				}}
			/>
			<div className="flex flex-col px-5 gap-6">
				{/* 챌린지 보상 */}
				<ChallengeRewards
					challengeId={challengeDetailData.challengeId}
					exp={500}
				/>

				{/* 업로드 상태에 따른 조건부 렌더링 */}
				{uploadStatus === "idle"        && <UploadIdleBox onFileSelect={handleFileUpload} />}
				{uploadStatus === "loading"     && <ChallengeUploadLoadingBox />}

				{uploadStatus === "complete"    && similarityResult && (
					<>
						<ChallengeUploadCompleteBox />
						<ChallengeSimilarityResult
							nickname={user.nickname}
							pitchSimilarities={similarityResult.pitchSimilarities}
							tempoSimilarities={similarityResult.tempoSimilarities}
							similarity={similarityResult.result.toFixed(0)}
							videoUrl={similarityResult.videoUrl}
						/>
						{/* <ChallengeAiAnalysis aiText="ㅇㅇ"/> */}
						{/* <ChallengeOtherAnalysis/> */}
					</>
				)}
				{(uploadStatus === "loading" || uploadStatus === "complete") && (
					<>
						<ShareBox isChallenge onShare={handleShare} />
						<div className="space-x-3 mx-auto">
							<Button
								className="bg-white text-black dark:bg-gray-200"
								onClick={() => setUploadStatus("idle")}
							>
								다시하기
							</Button>
							<Button
								className="bg-white text-black dark:bg-gray-200"
								onClick={handleGoBack}
							>
								돌아가기
							</Button>
						</div>
					</>
				)}
			</div>
			<div className="mb-2" />
		</div>
	);
}


