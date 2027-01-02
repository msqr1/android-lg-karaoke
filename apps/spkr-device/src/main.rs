mod daemon;
use clap::{Parser, ValueEnum};

#[derive(Parser)]
#[command(version = env!("CARGO_PKG_VERSION"))]

/// Mobile Karaoke speaker device server.
struct CLI {
  #[arg(name = "command", default_value_t = Command::QR, value_enum)]
  /// Daemon command
  cmd: Command,
}

#[derive(Clone, ValueEnum)]
enum Command {
  /// Start the server if necessary and get the server QR
  QR,
  /// Stop the server
  Stop,
  /// Restart the server and get a fresh server QR
  Restart,
}

fn main() {
  let args = CLI::parse();
  match args.cmd {
    Command::QR => println!("QR"),
    Command::Stop => println!("Stop"),
    Command::Restart => println!("Restart"),
  }
}
