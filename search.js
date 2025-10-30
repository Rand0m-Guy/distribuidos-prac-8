var searchBar = document.getElementById("searchBar");
var songTitle = document.getElementById("songTitle");
var imgContainer = document.getElementById("imgContainer");

async function searchSong() {
    if(searchBar.value.length < 3) {
        console.log("nuh uh");
        return;
    }

    let url = new URL("http://localhost:1235/search?title=" + searchBar.value);
    
    try {
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }
        const result = await response.json();

        songTitle.innerHTML = decodeURIComponent(result.title.replace(/\+/g, ' '));
        let img = document.createElement("img");
        img.style.setProperty('width', '40vw', 'important');
        img.style.setProperty('height', 'auto', 'important');
        img.src = decodeURIComponent(result.photoURL);
        imgContainer.innerHTML = '';
        imgContainer.appendChild(img);
        imgSrc = decodeURIComponent(result.photoURL);
        id_Video = result.videoID
        letra.innerHTML = "";
        playButton.innerHTML = "PLAY";
        activateVideo(result.videoID)

    } catch (error) {
        console.error(error.message);
    } 
}