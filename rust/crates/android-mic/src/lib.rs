use ndk::audio::{
  AudioCallbackResult, AudioDirection, AudioError, AudioFormat, AudioPerformanceMode,
  AudioSharingMode, AudioStream, AudioStreamBuilder,
};

fn open_mic() -> Result<AudioStream, AudioError> {
  let stream = AudioStreamBuilder::new()?
    .direction(AudioDirection::Input)
    .format(AudioFormat::PCM_I16)
    .channel_count(1)
    .sample_rate(48_000)
    .performance_mode(AudioPerformanceMode::LowLatency)
    // Fallbacks to Shared if unavailable
    .sharing_mode(AudioSharingMode::Exclusive)
    .data_callback(Box::new(move |_stream, data, num_frames| {
      // `data` is a raw pointer to `num_frames` 16-bit mono samples
      let samples = unsafe { std::slice::from_raw_parts(data as *const i16, num_frames as usize) };

      AudioCallbackResult::Continue
    }))
    .open_stream()?;
  stream.request_start()?;
  Ok(stream)
}

fn main() {}
