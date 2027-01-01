# CityCraft 0.1.0 (ainda NÃO compilado nem testado)

## Gerar o .jar pelo GitHub
1. Crie um repositório novo em github.com.
2. Envie TODO o conteúdo desta pasta, incluindo a pasta oculta `.github`
   (o GitHub Desktop envia tudo; pelo site, confira se `.github/workflows/build.yml` apareceu).
3. Abra a aba Actions > Compilar CityCraft. Baixe o artefato `citycraft-jar`.
   Se falhar, copie o erro e mande na conversa.

## Instalar
Instale o Fabric Loader para 1.21.11; coloque em `mods` o jar do CityCraft e o Fabric API 1.21.11.

## Usar (teste em um mundo NOVO, de preferência plano)
- Aba criativa CityCraft.
- Construtor de Ruas: clique A, clique B. Agachado + clique muda a largura (3 a 9).
- Gerador de Cidade: agachado + clique muda o tamanho. Dois cliques no mesmo bloco geram
  para o leste (+X) e o sul (+Z). APAGA tudo na área, sem desfazer.

## Implementado no código
Ruas retas com calçadas, linha central, faixas e postes; cidade em 3 tamanhos com casas,
prédios, padaria, mercado, praças e placas; construção progressiva com barra. Sem comandos.

## Limitações
Fechar o mundo durante a obra interrompe a construção (blocos já postos ficam).
Não há menu de configuração, NPCs, veículos, trânsito, mercado interativo, elevadores,
escadas rolantes, celulares nem economia.

## Testes
Feito: conferência de parte dos nomes nos mappings Yarn 1.21.11.
Pendente: compilação e todos os testes dentro do jogo.
