var letra = document.getElementById("letra");

async function getLyrics() {
    if(songTitle.innerHTML.length == 0) return;

    let url = new URL("http://localhost:1236/lyrics?title=" + songTitle.innerHTML);

    try {
        const response = await fetch(url);
        if (!response.ok) {
            letra.innerHTML = "No se encontró :(";
            return;
        }
        const result = await response.text();
        
        letra.innerHTML = result.replaceAll('\n', "<br>");
    } catch (error) {
        console.error(error.message);
    } 
}