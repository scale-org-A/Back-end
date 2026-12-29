import { JingoWarningModalProps } from "@/types/Jindo";

export default function JindoWarningModal({
	message,
	onClose,
}: JingoWarningModalProps) {
	return (
		<dialog className="fixed top-0 left-0 right-0 bottom-0 bg-black bg-opacity-50 flex justify-center items-center z-50">
			<div className="bg-white p-6 rounded-lg shadow-lg text-center w-80">
				<h2 className="text-lg font-semibold">{message}</h2>
				<button
					onClick={onClose}
					type="button"
					className="mt-4 px-6 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600"
				>
					닫기
				</button>
			</div>
		</dialog>
	);
}
