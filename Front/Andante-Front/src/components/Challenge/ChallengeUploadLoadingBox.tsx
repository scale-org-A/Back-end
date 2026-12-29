import {AnimatePresence, motion} from "framer-motion";
import {useEffect, useState} from "react";
import loadingAnimation from "@/assets/videos/loading_animation.gif";

export default function ChallengeUploadLoadingBox() {
	const messages = [
		"회원님의 연주를 감상중이에요...",
		"잠시만 기다려 주세요...",
		"연주를 분석하고 있어요...",
	];

	const [currentMessageIndex, setCurrentMessageIndex] = useState(0);

	useEffect(() => {
		const interval = setInterval(() => {
			setCurrentMessageIndex((prev) => (prev + 1) % messages.length);
		}, 4000); // 3초마다 메시지 변경

		return () => clearInterval(interval);
	}, []);

	return (
		<div className="w-full h-[240px] p-8 rounded-2xl border-2 border-dashed border-gray-300 flex flex-col items-center justify-center space-y-4 bg-[#F7F7FA] dark:bg-gray-700">
			{/* 로딩 애니메이션 비디오 */}
			<img
				src={loadingAnimation}
				autoPlay
				loop
                muted
                playsInline
                className="w-20 h-20 rounded-lg"
                alt="Loading..."
			/>

			{/* 로딩 텍스트 애니메이션 */}
			<div className="h-[24px] flex items-center justify-center">
				<AnimatePresence mode="wait">
					<motion.p
						key={currentMessageIndex}
						initial={{ opacity: 0, y: 20 }}
						animate={{ opacity: 1, y: 0 }}
						exit={{ opacity: 0, y: -20 }}
						transition={{
							duration: 0.5,
							ease: "easeInOut"
						}}
						className="text-center text-[#9B9B9B] font-semibold dark:text-gray-200"
					>
						{messages[currentMessageIndex]}
					</motion.p>
				</AnimatePresence>
			</div>
		</div>
	);
}
