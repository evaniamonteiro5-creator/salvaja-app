# SalvaJá 📥

App Android para baixar vídeos e músicas do YouTube, TikTok, Instagram, Kwai, Facebook, X e outros — no mesmo estilo do SnapTube, mas **leve, sem permissões estranhas e com poucos anúncios**.

Feito pela **Monteiro Sincera** (@monteirosinceraoficial).

## Baixar o app

Vá em **Releases** (lado direito da página do repositório) e baixe:
- `SalvaJa-...-celulares-novos.apk` → serve para quase todos os celulares
- `SalvaJa-...-celulares-antigos.apk` → só se o outro não instalar

## O que o app faz

- **Início:** barra para pesquisar ou colar link + grade de sites
- **Navegador dentro do app** com bloqueio de propaganda e o botão roxo de **baixar** quando você está num vídeo
- **Escolha de qualidade:** 4K, 2K, 1080p, 720p, 480p, 360p ou **MP3**
- **Downloads:** progresso, fila, cancelar, tentar de novo
- **Música:** lista de MP3 e player que **toca com a tela desligada**
- **Player de vídeo** com janelinha flutuante
- Aparece no **Compartilhar** de outros apps ("Baixar com SalvaJá")
- Detecta link copiado
- Salva em **Filmes/SalvaJa** e **Música/SalvaJa** (aparece na galeria)
- O motor de download (yt-dlp) se atualiza sozinho 1x por dia

## Segurança (diferente do SnapTube)

| | SnapTube | SalvaJá |
|---|---|---|
| Redes de anúncio | 6 | 0 (espaços prontos para 1) |
| Ler apps instalados | sim | não |
| Desenhar por cima de outros apps | sim | não |
| Instalar/desinstalar apps | sim | não |
| Acesso a todos os arquivos | sim | não |
| Ligar sozinho com o celular | sim | não |
| Ficar rodando escondido | sim | não (para quando acaba) |
| Rastreamento | Firebase, SensorsData… | nenhum |

## Onde ficam os anúncios (quando ativar)

Em `app/src/main/java/com/monteirosincera/salvaja/Anuncios.kt`:
- fim da tela inicial
- embaixo dos botões de qualidade
- um banner a cada 8 vídeos/músicas nas listas

Nada de anúncio em tela cheia, ao abrir o app, no meio do download ou por cima do vídeo.

## Mudar coisas

- **Cores:** `app/src/main/java/com/monteirosincera/salvaja/ui/Tema.kt`
- **Seus perfis:** começo de `ui/InicioTela.kt` (objeto `Perfis`)
- **Sites da grade:** `Sites.kt`

Cada alteração enviada para o GitHub gera um APK novo sozinho em **Actions** → **Releases**.

## Assinatura (para atualizações instalarem por cima)

Sem configuração, o APK sai com assinatura de teste — instala normal, mas a cada versão nova pode ser preciso desinstalar a anterior. Para assinatura fixa, crie em **Settings → Secrets and variables → Actions**:
`SALVAJA_KEYSTORE_B64`, `SALVAJA_KEYSTORE_SENHA`, `SALVAJA_KEY_ALIAS`, `SALVAJA_KEY_SENHA`.

## Aviso

Use só para baixar vídeos seus ou que você tem permissão para baixar.
