from lyricsgenius import Genius
from http.server import BaseHTTPRequestHandler, HTTPServer
from urllib.parse import urlparse, parse_qs
import json

with open('APIKey.json') as f:
    d = json.load(f)

genius = Genius(d['GeniusAPI']['key'])

def buscaLetra(cancion):
    try:
        song = genius.search_song(title=cancion)
    except:
        return 0
    return song.lyrics

class SimpleHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        parsed_url = urlparse(self.path)
        if parsed_url.path == "/lyrics":
            print("Busca letras")
            query_params = parse_qs(parsed_url.query)
            title = query_params.get("title")[0]
            
            response = buscaLetra(title)
            if response == 0:
                self.send_response(404)
                return

            self.send_response(200)
            self.send_header("Content-type", "text/plain")
            self.send_header("Access-Control-Allow-Origin", "https://practica.loca.lt")
            self.send_header("Access-Control-Allow-Methods", "GET")
            self.send_header("Access-Control-Allow-Headers", "Content-Type")
            self.end_headers()
            self.wfile.write(bytes(response, "utf-8"))
        else:
            self.send_response(401)

server = HTTPServer(("localhost", 1236), SimpleHandler)
server.serve_forever()