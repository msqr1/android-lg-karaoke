use serde::{Deserialize, Serialize};
use std::net::SocketAddr;

#[derive(Serialize, Deserialize, Debug)]
struct Header {
  magic: [u8; 6],
  schema_v: u8,
}

impl Header {
  pub const MAGIC: [u8; 6] = *b"Mk/Net";
  pub const SCHEMA_V: u8 = 0;
  pub fn new() -> Self {
    Self { magic: Self::MAGIC, schema_v: Self::SCHEMA_V }
  }
  pub fn is_compatible(&self) -> bool {
    return self.magic == Self::MAGIC && self.schema_v == Self::SCHEMA_V;
  }
}

#[derive(Serialize, Deserialize, Debug)]
pub enum LocalCmd {
  GetQr,
  Stop,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct Qr {
  hdr: Header,
  addr: SocketAddr,
}

impl Qr {
  pub fn new(addr: SocketAddr) -> Self {
    Self { hdr: Header::new(), addr }
  }

  pub fn to_bytes(&self) -> Result<Vec<u8>, pc::Error> {
    pc::to_stdvec(self)
  }

  pub fn from_bytes(bytes: &[u8]) -> Result<Self, pc::Error> {
    let hdr: Header = pc::from_bytes::<Header>(bytes)?;
    if !hdr.is_compatible() {
      return Err(pc::Error::DeserializeBadEncoding);
    }
    pc::from_bytes(bytes)
  }
}
#[derive(Serialize, Deserialize, Debug)]
pub struct ConnectReq {
  hdr: Header,
}

#[derive(Serialize, Deserialize, Debug)]
pub struct ConnectRep {
  hdr: Header,
}

impl ConnectRep {
  pub fn new(gain: f32, echo: u16) -> Self {
    Self { hdr: Header::new(), gain, echo }
  }

  pub fn to_bytes(&self) -> Result<Vec<u8>, pc::Error> {
    pc::to_stdvec(self)
  }

  pub fn from_bytes(bytes: &[u8]) -> Result<Self, pc::Error> {
    let hdr: Header = pc::from_bytes::<Header>(bytes)?;
    if !hdr.is_compatible() {
      return Err(pc::Error::DeserializeBadEncoding);
    }
    pc::from_bytes(bytes)
  }
}

#[derive(Serialize, Deserialize, Debug)]
pub struct AudioFx {
  hdr: Header,
  /// Unit: dB
  gain: f32,
  /// Unit: ms
  echo: u16,
}

impl AudioFx {
  pub fn new(gain: f32, echo: u16) -> Self {
    Self { hdr: Header::new(), gain, echo }
  }

  pub fn to_bytes(&self) -> Result<Vec<u8>, pc::Error> {
    pc::to_stdvec(self)
  }

  pub fn from_bytes(bytes: &[u8]) -> Result<Self, pc::Error> {
    let hdr: Header = pc::from_bytes::<Header>(bytes)?;
    if !hdr.is_compatible() {
      return Err(pc::Error::DeserializeBadEncoding);
    }
    pc::from_bytes(bytes)
  }
}
