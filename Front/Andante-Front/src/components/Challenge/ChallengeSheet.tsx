import { useNavigate } from "react-router";
import { FaLock, FaRegFilePdf } from "react-icons/fa6";
import { Document, Page, pdfjs } from "react-pdf";
import { useEffect, useRef, useState } from "react";
import { Button } from "@/components/ui/button.tsx";
import { useToast } from "@/hooks/use-toast";
import {
	Carousel,
	CarouselContent,
	CarouselItem,
	CarouselPrevious,
	CarouselNext,
} from "@/components/ui/carousel";
import {
	Dialog,
	DialogContent,
	DialogHeader,
	DialogTitle,
	DialogDescription,
} from "@/components/ui/dialog";
import { ChallengeSheetProps } from "@/types/Challenge.ts";
import useAuthStore from "@/lib/store/authStore";
import useUserStore from "@/lib/store/userStore";
import { Skeleton } from "@/components/ui/skeleton";

// pdfjs.GlobalWorkerOptions.workerSrc = new URL(
//     "pdfjs-dist/build/pdf.worker.min.mjs",
//     import.meta.url,
// ).toString();

pdfjs.GlobalWorkerOptions.workerSrc = "/pdf.worker.min.js";

export default function ChallengeSheet({
	songTitle,
	sheetUrl,
}: ChallengeSheetProps) {
	const { toast } = useToast();
	const navigate = useNavigate();
	const [maxPages, setMaxPages] = useState<number>(0);
	// 모달(dialog) 열림 여부
	const [dialogOpen, setDialogOpen] = useState(false);
	// Dialog에서 보여줄 초기 페이지 번호 (썸네일 클릭 시 해당 페이지 번호 설정)
	const [initialPage, setInitialPage] = useState<number>(1);
	// Dialog 내부 Carousel의 API를 저장할 state
	/* eslint-disable-next-line @typescript-eslint/no-explicit-any */
	const [dialogCarouselApi, setDialogCarouselApi] = useState<any>(null);
	const [fileSize, setFileSize] = useState<string>("크기 확인 중...");
	const [isLoading, setIsLoading] = useState(true);

	// PDF 미리보기 영역의 너비를 동적으로 조절하기 위한 ref와 state
	const previewRef = useRef<HTMLDivElement>(null);
	const [previewWidth, setPreviewWidth] = useState(520);

	// 파일 크기를 포맷팅하는 함수
	const formatFileSize = (bytes: number): string => {
		if (bytes === 0) return "0 Bytes";

		const k = 1024;
		const sizes = ["Bytes", "KB", "MB", "GB"];
		const i = Math.floor(Math.log(bytes) / Math.log(k));

		return parseFloat((bytes / k ** i).toFixed(1)) + sizes[i];
	};

	// 파일 크기를 가져오는 함수
	useEffect(() => {
		const getFileSize = async () => {
			try {
				const response = await fetch(sheetUrl, { method: "HEAD" });
				const size = response.headers.get("content-length");
				if (size) {
					const bytes = parseInt(size, 10);
					setFileSize(formatFileSize(bytes));
				} else {
					setFileSize("크기 알 수 없음");
				}
			} catch (error) {
				console.error("Failed to get file size:", error);
				setFileSize("크기 알 수 없음");
			}
		};

		getFileSize();
	}, [sheetUrl]);

	// PDF 로드 성공 시 전체 페이지 수를 저장하고 로딩 상태 해제
	const onDocumentLoadSuccess = ({ numPages }: { numPages: number }) => {
		setMaxPages(numPages);
		setIsLoading(false);
	};

	const pages = Array.from({ length: maxPages }, (_, index) => index + 1);

	const handleDownload = async () => {
		try {
			// 로딩 상태 처리 (선택사항)
			const response = await fetch(sheetUrl);
			const blob = await response.blob();

			// Blob URL 생성
			const url = window.URL.createObjectURL(blob);

			// 임시 a 태그 생성 및 클릭
			const link = document.createElement("a");
			link.href = url;
			link.download = `${songTitle}.pdf`; // 다운로드될 파일명 설정
			document.body.appendChild(link);
			link.click();

			// 정리
			document.body.removeChild(link);
			window.URL.revokeObjectURL(url);
		} catch (error) {
			console.error("Download failed:", error);
			toast({
				title: "다운로드 실패",
				description: "다운로드에 실패했습니다. 다시 시도해주세요.",
				variant: "destructive",
			});
		}
	};

	const handleThumbnailClick = (pageNum: number) => {
		setInitialPage(pageNum);
		setDialogOpen(true);
	};

	// 로그인 상태 체크
	const { token } = useAuthStore();
	const { user } = useUserStore();
	const isLoggedIn = token && user;

	// 로그인 버튼 클릭 핸들러
	const handleLogin = () => {
		navigate("/auth/login");
	};

	// Dialog가 열릴 때, dialogCarouselApi가 준비되면 한 번 scrollTo 호출
	useEffect(() => {
		if (dialogOpen && dialogCarouselApi) {
			dialogCarouselApi.scrollTo(initialPage - 1);
		}
	}, [dialogOpen, dialogCarouselApi, initialPage]);

	// Dialog 내부 Carousel에서 슬라이드가 변경될 때마다 initialPage 업데이트
	useEffect(() => {
		if (
			dialogOpen &&
			dialogCarouselApi &&
			typeof dialogCarouselApi.on === "function"
		) {
			const onSelect = () => {
				setInitialPage(dialogCarouselApi.selectedScrollSnap() + 1);
			};
			dialogCarouselApi.on("select", onSelect);
			return () => {
				dialogCarouselApi.off("select", onSelect);
			};
		}
		return () => {};
	}, [dialogOpen, dialogCarouselApi]);

	// 미리보기 영역의 너비를 측정하여 페이지 width를 동적으로 설정
	useEffect(() => {
		const updatePreviewWidth = () => {
			if (previewRef.current) {
				const currentWidth = previewRef.current.offsetWidth;
				// if the container's width is less than 600, use its full width; otherwise, default to 520
				setPreviewWidth(currentWidth < 600 ? currentWidth : 520);
			}
		};

		updatePreviewWidth();
		window.addEventListener("resize", updatePreviewWidth);
		return () => window.removeEventListener("resize", updatePreviewWidth);
	}, []);

	return (
		<div className="flex flex-col gap-4 p-5 border rounded-2xl">
			<div className="font-bold dark:text-gray-200">악보</div>
			{/* 미리보기 영역 */}
			<div ref={previewRef} className="border rounded h-[400px] overflow-scroll">
				{isLoading && (
					<div className="w-full h-full flex items-center justify-center">
						<div className="flex flex-col items-center gap-4">
							<Skeleton className="w-[520px] h-[400px]" />
							<span className="text-gray-500 animate-pulse">악보를 불러오는 중...</span>
						</div>
					</div>
				)}
				<Document
					file={sheetUrl}
					onLoadSuccess={onDocumentLoadSuccess}
					loading={
						<div className="w-full h-full flex items-center justify-center">
							<div className="flex flex-col items-center gap-4">
								<Skeleton className="w-[520px] h-[400px]" />
								<span className="text-gray-500 animate-pulse">악보를 불러오는 중...</span>
							</div>
						</div>
					}
				>
					<Page
						pageNumber={1}
						width={previewWidth}
						renderTextLayer={false}
						renderAnnotationLayer={false}
					/>
				</Document>
			</div>

			{/* 악보 캐러셀 영역 */}
			<div className="relative border rounded overflow-scroll">
				<Document file={sheetUrl} onLoadSuccess={onDocumentLoadSuccess}>
					<Carousel>
						<CarouselContent className="flex space-x-2">
							{pages.map((pageNum) => (
								<CarouselItem
									key={pageNum}
									className="basis-1/3"
									onClick={() => handleThumbnailClick(pageNum)}
								>
									<div className="border rounded">
										<Page
											pageNumber={pageNum}
											width={150}
											renderTextLayer={false}
											renderAnnotationLayer={false}
										/>
									</div>
								</CarouselItem>
							))}
						</CarouselContent>
						<CarouselPrevious />
						<CarouselNext />
					</Carousel>
				</Document>
				{!isLoggedIn && (
					<div className="absolute inset-0 flex items-center justify-center bg-white/70 backdrop-blur-sm">
						<FaLock size={24} />
					</div>
				)}
			</div>
			<div className="flex items-center justify-between p-4 bg-[#F7F7FA] rounded-xl cursor-pointer hover:bg-gray-100 dark:text-gray-200 dark:bg-gray-700">
				<div className="flex items-center gap-3">
					<FaRegFilePdf className="text-[#FF6B6B] text-2xl" />
					<div className="flex flex-col">
						<span className="font-semibold">{songTitle}.pdf</span>
						<span className="text-sm text-gray-500">{fileSize}</span>
					</div>
				</div>

				{isLoggedIn ? (
					<Button
						onClick={handleDownload}
						className="px-4 py-2 text-sm bg-white text-[#14B8CF] hover:text-[#0E8A9B] cursor-pointer dark:bg-gray-200 dark:text-gray-700"
					>
						다운로드
					</Button>
				) : (
					<Button
						onClick={handleLogin}
						className="z-10 dark:bg-gray-900 dark:text-gray-100"
					>
						로그인
					</Button>
				)}
			</div>

			{/* shadcn/ui Dialog 사용 – 모달 내부에 전체 PDF 페이지 Carousel */}
			<Dialog open={dialogOpen} onOpenChange={setDialogOpen}>
				<DialogContent className="max-w-[560px] h-[95vh] overflow-hidden">
					<DialogHeader>
						<DialogTitle>악보 미리보기</DialogTitle>
						<DialogDescription>
							페이지 {initialPage} / {maxPages}
						</DialogDescription>
					</DialogHeader>
					<Document file={sheetUrl}>
						<Carousel setApi={setDialogCarouselApi}>
							<CarouselContent className="flex  ">
								{pages.map((pageNum) => (
									<CarouselItem key={pageNum}>
										<div style={{ maxHeight: "90vh", overflowY: "auto" }}>
											{/* width는 부모 컨테이너의 크기에 따라 100%로 지정 */}
											<Page
												pageNumber={pageNum}
												width={500} // 또는, 필요시 '100%' 대신 컨테이너 크기에 맞게 조절하는 로직 적용
												renderTextLayer={false}
												renderAnnotationLayer={false}
											/>
										</div>
									</CarouselItem>
								))}
							</CarouselContent>
							<CarouselPrevious className="bg-gray-500 text-white p-2 rounded-full left-[-10px]">
								<span>&lt;</span>
							</CarouselPrevious>
							<CarouselNext className="bg-gray-500 text-white p-2 rounded-full left-[490px] z-1000">
								<span>&gt;</span>
							</CarouselNext>
						</Carousel>
					</Document>
				</DialogContent>
			</Dialog>
		</div>
	);
}
