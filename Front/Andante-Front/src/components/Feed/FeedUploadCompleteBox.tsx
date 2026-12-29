import {VideoIcon} from "lucide-react";
import {FeedUploadCompleteBoxProps} from "@/types/Feed.ts";
import {Button} from "@/components/ui/button.tsx";

export default function FeedUploadCompleteBox({
                                                  file,
                                                  onFileChange,
                                                  status,
                                              }: FeedUploadCompleteBoxProps) {
    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        const newFile = event.target.files?.[0];
        if (newFile) {
            onFileChange(newFile);
        }
    };
    return (
        <div className="relative w-full aspect-video rounded-lg overflow-hidden bg-black">
            {file && (
                <video
                    className="w-full h-full object-contain"
                    controls
                    src={URL.createObjectURL(file)}
                />
            )}

            <div className="absolute top-4 right-4 flex gap-2">
                <Button
                    variant="secondary"
                    size="icon"
                    className="rounded-full"
                    onClick={() => {
                        const input = document.createElement('input');
                        input.type = 'file';
                        input.accept = 'video/*';
                        input.onchange = (e) => handleFileChange(e as React.ChangeEvent<HTMLInputElement>);
                        input.click();
                    }}
                >
                    <VideoIcon className="h-4 w-4" />
                </Button>
            </div>
        </div>
    );

}