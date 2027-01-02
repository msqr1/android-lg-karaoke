use uniffi;
uniffi::setup_scaffolding!();
include!(concat!(env!("OUT_DIR"), "/uniffi_bindgen_kotlin_jni.uniffi.rs"));

#[uniffi::export]
fn add(a: i32, b: i32) -> i32 {
  a + b
}
