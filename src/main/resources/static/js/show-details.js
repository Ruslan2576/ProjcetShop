function selectPhoto(thumb) {
    document.getElementById('mainPhoto').src = thumb.src
    document.querySelectorAll('.thumb').forEach(t => t.classList.remove('active'))
    thumb.classList.add('active')
}