import { useEffect, useRef } from "react";
import { Link } from "react-router-dom";
import sysbol from "@/assets/images/symbol.png";
import { Button } from "@/components/ui/button";

export default function OnBoard() {
	const textDesktopRef = useRef<HTMLDivElement>(null);
	const textMobileRef = useRef<HTMLDivElement>(null);
	const speed: number = 100; // 글자 입력/삭제 속도 (ms)
	const letters: string =
		"일일 챌린지로 연주 영상을 업로드하세요\n연습을 통해 뱃지를 획득하세요!";

	// 줄바꿈 처리를 위한 함수
	const changeLineBreak = (letterArray: string[]): string[] =>
		letterArray.map((char) => (char === "\n" ? "<br>" : char));

	// 딜레이 기능
	const wait = (ms: number): Promise<void> =>
		new Promise((resolve) => setTimeout(resolve, ms));

	useEffect(() => {
		let isCancelled = false;

		// 두 ref에 동시에 텍스트를 업데이트하는 함수
		const updateText = (content: string) => {
			if (textDesktopRef.current) {
				textDesktopRef.current.innerHTML = content;
			}
			if (textMobileRef.current) {
				textMobileRef.current.innerHTML = content;
			}
		};

		// 타이핑 효과 함수
		const typing = async () => {
			const letterArr: string[] = changeLineBreak(letters.split(""));
			let lettersCopy: string[] = [...letterArr];

			while (!isCancelled && lettersCopy.length) {
				await wait(speed);
				const nextChar = lettersCopy.shift();
				if (nextChar) {
					// 기존 텍스트와 결합하여 업데이트
					const currentText =
						textDesktopRef.current?.innerHTML ||
						"" ||
						textMobileRef.current?.innerHTML ||
						"";
					updateText(currentText + nextChar);
				}
			}
			// 타이핑 완료 후 잠시 대기 후 지우기 시작
			await wait(1500);
			remove();
		};

		// 글자 지우는 효과 함수
		const remove = async () => {
			let letterArr: string[] = changeLineBreak(letters.split(""));
			while (!isCancelled && letterArr.length) {
				await wait(speed);
				letterArr.pop();
				updateText(letterArr.join(""));
			}
			// 지우기 완료 후 잠시 대기 후 다시 타이핑 시작
			await wait(1000);
			typing();
		};

		// 초기 딜레이 후 타이핑 효과 시작
		const startTyping = async () => {
			await wait(1500);
			typing();
		};

		startTyping();

		return () => {
			isCancelled = true;
		};
	}, [letters, speed]);

	return (
		<>
			{/* 데스크탑 레이아웃 */}
			<div className="hidden md:flex h-screen">
				{/* 왼쪽 화면: 갤럭시 탭 프레임 + 동영상 */}
				<div className="w-1/2 flex flex-col items-center justify-center bg-gray-100">
					<h1
						className="onboard-text text-3xl font-medium text-center mb-8 leading-[40px] h-20"
						ref={textDesktopRef}
					></h1>
					<div className="relative overflow-hidden w-full max-w-[700px] aspect-[1024/768] flex items-center justify-center">
						<img
							src="/src/assets/images/galaxyTab.png"
							alt="갤럭시탭프레임"
							className="w-full h-auto shadow-[10px_10px_20px_rgba(0,0,0,0.4)]"
						/>
						<div className="absolute top-[9.5%] left-[1.5%] w-[97%] h-[81%]">
							<video
								className="w-full h-full object-cover rounded-lg"
								autoPlay
								loop
								muted
								playsInline
							>
								<source
									src="/src/assets/videos/onboard_video.mp4"
									type="video/mp4"
								/>
								동영상을 지원하지 않는 브라우저입니다.
							</video>
						</div>
					</div>
				</div>

				{/* 오른쪽 화면 */}
				<div className="w-1/2 flex flex-col gap-10 items-center justify-center bg-gray-50 dark:bg-gray-900">
					<div className="flex items-center">
						<img src={sysbol} alt="logo" className="h-20" />
						<p className="hidden 2xs:block font-medium text-6xl leading-10 ml-1 dark:text-gray-300">
							안단테
						</p>
					</div>
					<div className="flex space-x-4">
						<Link to="/home">
							<Button className="px-6 py-3 h-12 bg-[#1BD8F2] text-white text-2xl rounded-2xl hover:bg-[#14B8CF] transition-colors text-center animate-pulse">
								홈으로 가기
							</Button>
						</Link>
						<Link to="/auth/login">
							<Button className="px-6 py-3 h-12 bg-yellow-500 text-white text-2xl  rounded-2xl hover:bg-yellow-600 transition-colors animate-pulse">
								SNS로 로그인
							</Button>
						</Link>
					</div>
				</div>
			</div>

			{/* 모바일 레이아웃 */}
			<div className="md:hidden flex flex-col items-center justify-center h-screen">
				{/* 타이핑 텍스트 */}
				<h1
					className="onboard-text text-xl font-medium text-center mb-8 leading-[40px] h-20"
					ref={textMobileRef}
				></h1>
				<div className="relative overflow-hidden rounded-2xl w-full max-w-[700px] aspect-[1024/768] flex items-center justify-center">
					<img
						src="/src/assets/images/galaxyTab.png"
						alt="갤럭시탭프레임"
						className="w-full h-auto shadow-[0_10px_20px_rgba(0,0,0,0.4)] border-none bg-gray-50 dark:bg-gray-900 rounded-3xl"
					/>
					<div className="absolute top-[9.5%] left-[1.5%] w-[97%] h-[81%]">
						<video
							className="w-full h-full object-cover rounded-lg"
							autoPlay
							loop
							muted
							playsInline
						>
							<source
								src="/src/assets/videos/onboard_video.mp4"
								type="video/mp4"
							/>
							동영상을 지원하지 않는 브라우저입니다.
						</video>
					</div>
				</div>
				<div className="w-full max-w-[400px] p-8 rounded-2xl shadow-lg flex flex-col items-center justify-center mt-6">
					<div className="flex items-center mb-4">
						<img src={sysbol} alt="logo" className="h-16" />
						<p className="font-bold text-3xl ml-2 text-gray-900">안단테</p>
					</div>
					<div className="flex space-x-4">
						<Link to="/home">
							<Button className="px-6 py-3 h-10 bg-[#1BD8F2] text-white text-lg rounded-2xl hover:bg-[#14B8CF] transition-colors text-center animate-pulse">
								홈으로 가기
							</Button>
						</Link>
						<Link to="/auth/login">
							<Button className="px-6 py-3 h-10 bg-yellow-500 text-white text-lg rounded-2xl hover:bg-yellow-600 transition-colors animate-pulse">
								SNS로 로그인
							</Button>
						</Link>
					</div>
				</div>
			</div>
		</>
	);
}
