"""Conecta o app de demonstração ao edge-tts pelo computador."""

import asyncio
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import edge_tts

VOICE = "pt-BR-FranciscaNeural"
ADDRESS = ("127.0.0.1", 8765)


async def synthesize(text):
    audio = bytearray()
    async for part in edge_tts.Communicate(text, VOICE).stream():
        if part["type"] == "audio":
            audio.extend(part["data"])
    return audio


class SpeechHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/speech":
            self.send_error(404)
            return

        try:
            length = int(self.headers.get("Content-Length", "0"))
            if not 1 <= length <= 16_000:
                raise ValueError
            text = self.rfile.read(length).decode("utf-8").strip()
            if not text:
                raise ValueError
        except ValueError:
            self.send_error(400, "Expected recipe text in UTF-8")
            return

        try:
            audio = asyncio.run(asyncio.wait_for(synthesize(text), timeout=12))
            if not audio:
                raise RuntimeError
        except Exception:
            self.send_error(502, "Speech synthesis unavailable")
            return

        self.send_response(200)
        self.send_header("Content-Type", "audio/mpeg")
        self.send_header("Content-Length", str(len(audio)))
        self.end_headers()
        try:
            self.wfile.write(audio)
        except (BrokenPipeError, ConnectionResetError):
            # A pessoa pode cancelar a leitura durante a geração.
            pass


if __name__ == "__main__":
    print("Francisca pronta para o app em http://127.0.0.1:8765", flush=True)
    ThreadingHTTPServer(ADDRESS, SpeechHandler).serve_forever()
