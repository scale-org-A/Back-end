import { FaArrowDown } from "react-icons/fa";
import { motion } from "framer-motion";

export default function ChallengeUploadCompleteBox() {
	return (
		<motion.div
			initial={{ opacity: 0, y: 20 }}
			animate={{ opacity: 1, y: 0 }}
			transition={{ duration: 0.5 }}
			className="w-full p-8 rounded-2xl border-2 border-dashed border-gray-300 bg-[#F7F7FA] dark:bg-gray-700 dark:border-gray-600 transition-colors duration-200"
		>
			<div className="flex flex-col items-center justify-center gap-6">
				<motion.img
					initial={{ scale: 0 }}
					animate={{ scale: 1 }}
					transition={{ delay: 0.2, duration: 0.5 }}
					src="../../src/assets/images/smiling-face.png"
					alt="smiling-face"
					className="size-12 dark:opacity-90"
				/>
				<motion.div
					initial={{ opacity: 0 }}
					animate={{ opacity: 1 }}
					transition={{ delay: 0.4, duration: 0.5 }}
					className="text-center text-[#9B9B9B] font-semibold dark:text-gray-200 transition-colors"
				>
					다 들었어요!
					<div>결과를 확인해주세요</div>
				</motion.div>
				<motion.div
					initial={{ opacity: 0, y: -10 }}
					animate={{ opacity: 1, y: 0 }}
					transition={{ 
						delay: 0.6, 
						duration: 0.5,
						repeat: Infinity,
						repeatType: "reverse",
						repeatDelay: 0.5
					}}
				>
					<FaArrowDown className="size-6 text-[#9B9B9B] dark:text-gray-300 transition-colors" />
				</motion.div>
			</div>
		</motion.div>
	);
}