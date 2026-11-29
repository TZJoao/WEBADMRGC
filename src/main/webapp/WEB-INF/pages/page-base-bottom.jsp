 
  
   <!-- O SCRIPT QUE ESTÁ FALTANDO PARA DAR AÇÃO AO MENU -->
    <script>
        document.addEventListener("DOMContentLoaded", function() {
            const menuList = document.getElementById('menu-list');
            const indicator = document.getElementById('indicator');
            const links = menuList.querySelectorAll('li a:not(.disabled-option)');

            // Função que move a barra azul para o item correto
            function moveIndicator(element) {
                if (!element) return;
                const elementTop = element.offsetTop;
                const elementHeight = element.offsetHeight;

                indicator.style.top = elementTop + 'px';
                indicator.style.height = elementHeight + 'px';
            }

            // Ativa o indicador visual no primeiro item que tiver a classe 'active'
            const activeLink = menuList.querySelector('a.active');
            if (activeLink) {
                moveIndicator(activeLink);
            }

            // Escuta o clique de cada botão do menu
            links.forEach(link => {
                link.addEventListener('click', function(e) {
                    // Impede o link '#' de atualizar a página do zero
                    if (this.getAttribute('href') === '#') {
                        e.preventDefault();
                    }

                    // Remove o estado ativo dos outros botões
                    links.forEach(l => l.classList.remove('active'));
                    
                    // Ativa o botão clicado
                    this.classList.add('active');
                    
                    // Move a barra azul deslizante para o botão clicado
                    moveIndicator(this);
                });
            });
        });
    </script>
</body>
</html>    