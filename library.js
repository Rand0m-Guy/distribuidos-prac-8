var songListContainer = document.getElementById("songList");

var imgSrc;
var id_Video;

async function obtenerDatos() {
    let url = "http://localhost:1234/library";
    
    document.getElementById("songList").innerHTML = '';

    try {
        const response = await fetch(url);
        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }
        const result = await response.json();

        for (let i in result) {
            let button = document.createElement("button");
            button.innerHTML = result[i][0];
            button.id = result[i][1];
            button.setAttribute('data-photoURL', result[i][2]);
            button.onclick = function() {
                SongClick(button);
            };
            songListContainer.appendChild(button);
        }
    } catch (error) {
        console.error(error.message);
    }    
}

function SongClick(ele) {
    letra.innerHTML = "";
    playButton.innerHTML = "PLAY";
    imgSrc = ele.getAttribute('data-photoURL');
    id_Video = ele.id;
    let img = document.createElement("img");
    img.style.setProperty('width', '40vw', 'important');
        img.style.setProperty('height', 'auto', 'important');
    img.src = ele.getAttribute('data-photoURL');
    imgContainer.innerHTML = '';
    imgContainer.appendChild(img);
    songTitle.innerHTML = ele.innerHTML;
    activateVideo(ele.id);
}

async function addSong() {
    var url = "http://127.0.0.1:1234/library";
    const jsonObj = {
        titulo: songTitle.innerHTML,
        videoURL: id_Video,
        photoURL: imgSrc
    };

    try {
        const response = await fetch(url, {
            method: "POST",
            body: JSON.stringify(jsonObj),
            headers: {
                "Content-type": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error(`Response status: ${response.status}`);
        }

        const a = await response.text();
        if(a == "Y") {
            obtenerDatos();
        } else {
            console.log(":(")
        }
    } catch (error) {
        console.error(error.message);
    }   
}

obtenerDatos();