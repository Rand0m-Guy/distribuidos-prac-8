var player = null;
var playButton = document.getElementById("playButton");

let YTReady = false;

function onYouTubeIframeAPIReady() {
    YTReady = true;
}

function configurePlayer() {
    var tag = document.createElement('script');

    tag.src = "https://www.youtube.com/iframe_api";
    var firstScriptTag = document.getElementsByTagName('script')[0];
    firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
}

function activateVideo(videoID) {
    destroyVideo();

    if (!YTReady || typeof YT === "undefined") {
        console.warn("YT not ready yet, retrying...");
        setTimeout(() => activateVideo(videoID), 100); // retry in 100ms
        return;
    }

    player = new YT.Player('player', {
        height: '390',
        width: '640',
        videoId: videoID,
        playerVars: {
        'playsinline': 1,
        'enablejsapi': 1
        }
    });
}

function destroyVideo() {
    if(player != null) {
        player.destroy();
        player = null;
    }
}

function toggleStatus() {
    if (player.getPlayerState() == YT.PlayerState.PLAYING) {
        player.pauseVideo();
        playButton.innerHTML = "PLAY";
    } else {
        player.playVideo();
        playButton.innerHTML = "PAUSE";
    }
}

function stopVideo() {
    player.pauseVideo();
}

configurePlayer();