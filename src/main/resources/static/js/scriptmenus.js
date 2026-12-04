const btn = document.getElementById('menu-btn');
const menu = document.getElementById('menu');

const btn_usuario = document.getElementById('menu-usuario-btn');
const menu_usuario = document.getElementById('menu-usuario');

if (btn && menu) {
    btn.addEventListener('click', navToggleMenu);
}

function navToggleMenu() {
    btn.classList.toggle('open');
    menu.classList.toggle('flex');
    menu.classList.toggle('hidden');

    if (btn.classList.contains('open')) {
        btn_usuario?.classList.add('hidden');
    } else {
        btn_usuario?.classList.remove('hidden');
    }
}

if (btn_usuario && menu_usuario) {
    btn_usuario.addEventListener('click', navToggleUsuario);
}

function navToggleUsuario() {
    menu_usuario.classList.toggle('flex');
    menu_usuario.classList.toggle('hidden');

    if (!menu_usuario.classList.contains('hidden')) {
        btn?.classList.add('hidden');
    } else {
        btn?.classList.remove('hidden');
    }
}

// Fecha o menu mobile após clicar em uma opção de navegação
document.body.addEventListener('htmx:beforeRequest', function (event) {

    const menu = document.getElementById('menu');

    console.log('HTMX beforeRequest disparado');
    console.log('Elemento que iniciou:', event.detail.elt);
    console.log('Menu mobile:', menu);

    if (menu && menu.contains(event.detail.elt)) {
        console.log('Requisição iniciada pelo menu mobile');
        menu.dataset.fecharAposRequisicao = 'true';
    }
});

document.body.addEventListener('htmx:afterRequest', function (event) {

    const menu = document.getElementById('menu');
    const btn = document.getElementById('menu-btn');

    console.log('HTMX afterRequest disparado');

    if (!menu || !btn) return;

    if (menu.dataset.fecharAposRequisicao === 'true') {

        console.log('Fechando menu mobile');

        delete menu.dataset.fecharAposRequisicao;

        if (window.innerWidth < 768 &&
            !menu.classList.contains('hidden')) {
            navToggleMenu();
        }
    }
});