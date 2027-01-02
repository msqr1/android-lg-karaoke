use serde::{Deserialize, Serialize};
use std::net::SocketAddr;

#[derive(Serialize, Deserialize, Debug, Eq, PartialEq)]
struct QRData {
  magic: String,
  schema_v: u8,
  addr: SocketAddr,
}

impl QRData {
  pub const MAGIC: &'static str = "mk/QR";
  pub const SCHEMA_V: u8 = 0;

  pub fn new(addr: SocketAddr) -> Self {
    Self { magic: Self::MAGIC.to_string(), schema_v: Self::SCHEMA_V, addr }
  }

  pub fn to_bytes(&self) -> Result<Vec<u8>, pc::Error> {
    pc::to_stdvec(self)
  }

  pub fn from_bytes(bytes: &[u8]) -> Result<Self, pc::Error> {
    let decoded: Self = pc::from_bytes(bytes)?;
    if decoded.magic != Self::MAGIC || decoded.schema_v != Self::SCHEMA_V {
      return Err(pc::Error::DeserializeBadEncoding);
    }
    Ok(decoded)
  }
}
