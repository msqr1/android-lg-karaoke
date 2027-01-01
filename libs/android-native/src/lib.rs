use uniffi;
include!(concat!(env!("OUT_DIR"), "/uniffi_bindgen_kotlin_jni.uniffi.rs"));

#[uniffi::export]
fn add(a: u32, b: u32) -> u32 {
  a + b
}
