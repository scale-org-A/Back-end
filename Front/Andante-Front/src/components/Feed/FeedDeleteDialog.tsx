import {
	Dialog,
	DialogContent,
	DialogHeader,
	DialogTitle,
	DialogDescription,
	DialogFooter,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";

export interface FeedDeleteDialogProps {
	isOpen: boolean;
	onCancel: () => void;
	onConfirm: () => void;
}

export default function FeedDeleteDialog({
	isOpen,
	onCancel,
	onConfirm,
}: FeedDeleteDialogProps) {
	return (
		<Dialog
			open={isOpen}
			onOpenChange={(open) => {
				if (!open) onCancel();
			}}
		>
			<DialogContent className="sm:max-w-[425px] dark:bg-gray-800">
				<DialogHeader>
					<DialogTitle>피드 삭제</DialogTitle>
					<DialogDescription>정말로 피드를 삭제하시겠습니까?</DialogDescription>
				</DialogHeader>
				<DialogFooter>
					<Button variant="outline" onClick={onCancel}>
						취소
					</Button>
					<Button variant="destructive" onClick={onConfirm}>
						삭제
					</Button>
				</DialogFooter>
			</DialogContent>
		</Dialog>
	);
}
