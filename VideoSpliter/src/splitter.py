import os
import sys
import subprocess


def split_video(video_path, output_folder, segment_length_seconds):

    if not os.path.exists(output_folder):
        os.makedirs(output_folder)

    print("Getting video information...", flush=True)

    probe_cmd = [
        "ffprobe",
        "-v", "error",
        "-show_entries", "format=duration",
        "-of", "default=noprint_wrappers=1:nokey=1",
        video_path
    ]

    result = subprocess.run(
        probe_cmd,
        capture_output=True,
        text=True
    )

    duration = float(result.stdout.strip())

    base_name = os.path.splitext(
        os.path.basename(video_path)
    )[0]

    ext = os.path.splitext(video_path)[1]

    total_parts = int(duration // segment_length_seconds)

    if duration % segment_length_seconds != 0:
        total_parts += 1

    print(f"TOTAL_PARTS:{total_parts}", flush=True)

    start_time = 0
    part = 1

    while start_time < duration:

        print(f"PROCESSING:{part}", flush=True)

        current_duration = min(
            segment_length_seconds,
            duration - start_time
        )

        output_file = os.path.join(
            output_folder,
            f"{base_name}_part_{part}{ext}"
        )

        ffmpeg_cmd = [
            "ffmpeg",
            "-ss", str(start_time),
            "-i", video_path,
            "-t", str(current_duration),
            "-c", "copy",
            "-avoid_negative_ts", "1",
            "-y",
            output_file
        ]

        subprocess.run(
            ffmpeg_cmd,
            stdout=subprocess.DEVNULL,
            stderr=subprocess.DEVNULL
        )

        print(f"COMPLETED:{part}", flush=True)

        start_time += segment_length_seconds
        part += 1

    print("FINISHED", flush=True)


if __name__ == "__main__":

    video_path = sys.argv[1]
    output_folder = sys.argv[2]
    duration = int(sys.argv[3])

    split_video(
        video_path,
        output_folder,
        duration
    )
