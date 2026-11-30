# VelarisPetCare — Guia de Git e GitHub para o grupo

> **Para quem está começando:** sigam os passos na ordem. Sempre leiam o resultado dos comandos antes de executar o próximo. Se aparecer um erro ou conflito que vocês não entenderem, **parem e peçam ajuda** — não tentem resolver apagando arquivos ou usando `--force`.

## 1. Como vamos trabalhar

Teremos **duas branches fixas** e **uma branch para cada tarefa**:

- **`main`** — versão principal e estável. **Ninguém envia código direto para ela.**
- **`develop`** — recebe funcionalidades revisadas, por meio de Pull Requests (PRs). **Ninguém envia código direto para ela.**
- **`feat/nome-da-tarefa`** — branch criada por um integrante para desenvolver uma tarefa. Cada tarefa deve ter sua própria branch.

Fluxo:

```text
feat/login ----------- PR ----\
feat/cadastro-pets --- PR -----+--> develop ---- PR de integração --> main
feat/agendamentos ---- PR ----/
```

**Regras do grupo:**
1. Cada pessoa desenvolve na **sua própria branch**, criada a partir da `develop` atualizada.
2. Antes de abrir um PR, atualiza sua branch com as mudanças mais recentes da `develop` usando `fetch` + `rebase`.
3. PR de funcionalidade: **`feat/...` → `develop`**. PR de versão estável: **`develop` → `main`** (feito pelo responsável pela integração).
4. Cada PR deve ser **revisado e testado antes do merge**. Não aprovar um PR só porque não houve conflitos no Git.
5. Combinem antes quando duas pessoas precisarem alterar o **mesmo arquivo** ou a **mesma funcionalidade**. Branches separam o trabalho, mas não impedem conflitos.
6. Nunca enviem senhas, tokens, arquivos `.env` reais ou outras credenciais para o GitHub.

---

## 2. Primeira vez: instalar e configurar

### 2.1. Verificar se o Git está instalado

Abra o terminal (pode ser o terminal do VS Code) e execute:

```bash
git --version
```

Se aparecer uma versão, o Git está instalado. Caso não esteja, instale o Git no computador antes de continuar.

### 2.2. Configurar nome e e-mail (uma vez por computador)

```bash
git config --global user.name "Seu Nome"
git config --global user.email "seu-email@exemplo.com"
```

Use o e-mail associado à sua conta do GitHub (ou um e-mail `noreply` configurado na conta).

Confira:

```bash
git config --global user.name
git config --global user.email
```

> **Importante:** nome e e-mail identificam seus commits, mas **não fazem login** no GitHub. Ao enviar por HTTPS, o GitHub utiliza um método de autenticação, como o Git Credential Manager ou um token de acesso pessoal. **A senha comum do GitHub não funciona como senha do Git no terminal.** SSH também pode ser configurado como alternativa.

### 2.3. Aceitar o convite para o repositório

Aceite o convite da organização **VelarisPetCare** enviado pelo responsável. Confirme que você tem acesso ao repositório do grupo.

---

## 3. Clonar o projeto (uma vez por computador)

No GitHub, abra o repositório da organização, clique em **Code** e copie o endereço **HTTPS**.

Exemplo (confirme o endereço exato no GitHub):

```bash
git clone https://github.com/VelarisPetCare/VelarisPetCare.git
```

Entre na pasta criada:

```bash
cd VelarisPetCare
```

Verifique a conexão:

```bash
git remote -v
```

Deve aparecer `origin` apontando para o repositório no GitHub.

> **Não execute `git init` dentro de um projeto que você acabou de clonar.** O `git clone` já configurou o repositório Git.

### 3.1. Conhecer as branches

```bash
git branch -a
```

Se a `develop` ainda não existir localmente, mas existir no GitHub:

```bash
git fetch origin
git switch --track origin/develop
```

Se você já tiver uma `develop` local, basta usar `git switch develop`.

---

## 4. Começar uma tarefa nova (sempre faça isto)

**Exemplo:** você vai construir a tela de login.

**Passo 1 — Ir para a `develop`:**

```bash
git switch develop
```

**Passo 2 — Baixar as alterações aprovadas:**

```bash
git pull --ff-only origin develop
```

**Passo 3 — Criar e entrar na sua branch:**

```bash
git switch -c feat/login
```

**Passo 4 — Confirmar a branch atual:**

```bash
git branch --show-current
```

Deve aparecer `feat/login`.

> O nome `feat/login` é só um exemplo. Para outra tarefa, use outro nome: `feat/cadastro-pets`, `feat/agendamentos`, `fix/erro-validacao` etc. **Não reutilize uma branch de tarefa que já foi concluída e integrada.**
>
> Se o Git impedir a troca de branch por causa de alterações locais, **não as descarte**. Termine e faça commit do seu trabalho ou peça orientação antes de mudar de branch.

---

## 5. Salvar seu trabalho: `add`, `commit` e `push`

Faça suas alterações no código. Depois, dentro da pasta do projeto:

### Passo 1 — Ver o que foi modificado

```bash
git status
```

Esse comando mostra arquivos novos, modificados e o que já está preparado para o commit.

Opcionalmente, veja as diferenças:

```bash
git diff
```

### Passo 2 — Selecionar os arquivos (`git add`)

**Preferencialmente, adicione só os arquivos da sua tarefa:**

```bash
git add caminho/do/arquivo
```

Se você conferiu todos os arquivos modificados e **todos** pertencem ao seu trabalho:

```bash
git add .
```

> `git add` **não envia nada ao GitHub**. Apenas prepara o que entrará no próximo commit. Tenha cuidado para não incluir `.env`, senhas, arquivos temporários ou alterações de outra tarefa.

Confira o que entrará no commit:

```bash
git diff --staged
git status
```

### Passo 3 — Criar o commit (`git commit`)

```bash
git commit -m "feat: add login page"
```

O commit é um **registro local** das alterações selecionadas. Exemplos de mensagens:

- `feat: add pet registration`
- `fix: correct email validation`
- `docs: update project instructions`

Faça commits pequenos, com mudanças relacionadas entre si.

### Passo 4 — Enviar a sua branch (`git push`)

**Na primeira vez que enviar essa branch:**

```bash
git push -u origin feat/login
```

**Nas próximas vezes, nessa mesma branch:**

```bash
git push
```

Agora seus commits estarão disponíveis no GitHub, **na sua branch**, e não na `develop` nem na `main`.

**Resumo para memorizar:**

```text
git add    = escolher o que vai ser salvo
git commit = registrar as alterações no histórico local
git push   = enviar os commits para o GitHub
```

---

## 6. Antes de abrir o PR: atualizar com `rebase`

Enquanto você desenvolvia a tela de login, outras pessoas podem ter integrado alterações à `develop`. Sua branch precisa ser atualizada **antes de pedir o merge**.

O `rebase` reaplica seus commits sobre a versão mais recente da `develop`. Ele **não garante, sozinho, que o código ficou correto**: ainda é necessário conferir conflitos, testar e revisar.

**Atenção: só faça rebase da sua branch de tarefa. Não faça rebase da `main` nem da `develop`. E não reescreva uma branch na qual outra pessoa também esteja trabalhando.**

### Passo 1 — Salvar o trabalho e conferir

```bash
git status
```

O ideal é ver `working tree clean` (nenhuma alteração pendente). Se houver mudanças em andamento, **faça commit primeiro**. Não comece o rebase com arquivos modificados sem entender a situação.

### Passo 2 — Estar na sua branch

```bash
git switch feat/login
```

### Passo 3 — Buscar as novidades do GitHub

```bash
git fetch origin
```

> `fetch` baixa as informações mais recentes do GitHub, mas **não mistura automaticamente** o código de outra branch na sua.

### Passo 4 — Aplicar seu trabalho sobre a `develop` mais recente

```bash
git rebase origin/develop
```

Se terminar sem conflitos, ótimo! **Teste o projeto novamente**, pois alterações de outros colegas podem afetar o funcionamento mesmo sem gerar conflito no Git.

### Passo 5 — Atualizar sua branch no GitHub

- **Se você ainda não tinha feito push da branch:** `git push -u origin feat/login`.
- **Se já tinha feito push e o rebase reescreveu commits:** normalmente precisará usar:

```bash
git push --force-with-lease origin feat/login
```

**Cuidado:** esse comando reescreve o histórico **remoto da sua branch de tarefa**. Use somente quando a branch for sua, ninguém mais trabalhar nela e você tiver conferido o rebase. O `--force-with-lease` é mais seguro que `--force`, mas ainda exige atenção. **Nunca use esse comando em `main` ou `develop`.** Se alguém compartilha sua branch, peça ajuda em vez de forçar o push.

> Se você quiser evitar esse passo enquanto está aprendendo, faça o `fetch` + `rebase` **antes do primeiro push** da sua branch. Durante o desenvolvimento, se já existir uma PR/branch publicada, siga o procedimento com cuidado e avise o grupo.

---

## 7. E se o `rebase` mostrar conflito?

Um conflito pode acontecer quando duas pessoas alteraram a mesma parte de um arquivo. **Não é sinal de que alguém errou**, mas precisa ser resolvido com atenção.

**Exemplo do que pode aparecer no arquivo:**

```text
<<<<<<< HEAD
Código que veio da develop
=======
Código que veio do seu commit
>>>>>>> algum-commit
```

> Durante um `rebase`, **não confie cegamente** nos botões "Accept Current" e "Accept Incoming": a interpretação de "atual" e "recebido" pode ser diferente da esperada. Compare as duas partes e mantenha a versão correta (às vezes é preciso combinar as duas).

**Como resolver:**

1. Execute `git status` para descobrir quais arquivos estão em conflito.
2. Abra cada arquivo indicado, entenda as duas mudanças e ajuste o código. **Converse com o autor da outra mudança quando houver dúvida.**
3. Remova os marcadores `<<<<<<<`, `=======` e `>>>>>>>` do arquivo, deixando apenas o código correto.
4. Marque o conflito como resolvido:

```bash
git add caminho/do/arquivo
```

5. Continue o rebase:

```bash
git rebase --continue
```

6. Se surgirem outros conflitos, repita o processo.
7. Quando terminar, execute os testes e confira `git status`.

**Se você não souber resolver, pode cancelar o rebase sem apagar seus commits anteriores:**

```bash
git rebase --abort
```

> **Não use** `git reset --hard`, `git clean -fd`, `git push --force` nem apague arquivos para “resolver” conflitos. Esses comandos podem descartar trabalho. Em caso de dúvida, mostre a mensagem de erro a outro integrante.

---

## 8. Abrir um Pull Request (PR)

Depois de fazer push, atualizar sua branch e testar:

1. Abra o repositório **VelarisPetCare** no GitHub.
2. Acesse a aba **Pull requests** e clique em **New pull request** (ou use **Compare & pull request**, quando aparecer).
3. **Configure exatamente:**
   - **Base:** `develop` — branch que **vai receber** suas alterações.
   - **Compare:** `feat/login` — branch que **contém** suas alterações.
4. Confira a lista de arquivos modificados (**Files changed**). Veja se só existem mudanças ligadas à sua tarefa.
5. Coloque um título claro, por exemplo: `feat: add login page`.
6. Na descrição, explique **o que foi feito**, **como testar**, se há alguma **pendência** e, se possível, inclua imagens de alterações visuais.
7. Clique em **Create pull request**.
8. Peça revisão a um colega ou ao responsável pela integração. **O autor não deve fazer merge sem revisão combinada pelo grupo.**
9. Se precisarem de correções, faça novos commits na mesma branch e dê `git push` (o PR será atualizado automaticamente).
10. **Somente depois da aprovação e dos testes**, façam o merge na `develop`.

**Nunca inverta `base` e `compare`!** Para uma funcionalidade, o destino é `develop`, **não** `main`.

### O que fazer depois que o PR for integrado?

Atualize sua `develop`:

```bash
git switch develop
git pull --ff-only origin develop
```

Crie uma **nova branch** para a próxima tarefa:

```bash
git switch -c feat/proxima-tarefa
```

Se quiser apagar a branch local antiga **depois de confirmar que o PR foi integrado**, use `git branch -d feat/login`. Não é obrigatório apagar.

---

## 9. Quando a `develop` vai para a `main`?

O responsável pela integração verifica que as funcionalidades estão revisadas e funcionando. Então abre um **PR separado**:

- **Base:** `main`
- **Compare:** `develop`

Após a revisão e os testes, o grupo aprova o merge. **Ninguém deve enviar diretamente para a `main`.**

---

## 10. Problemas comuns

| Situação | O que fazer |
| --- | --- |
| `git push` pede autenticação | Configure autenticação HTTPS (Git Credential Manager/token) ou SSH. A senha comum da conta não serve. |
| `git switch develop` diz que a branch não existe | Rode `git fetch origin` e, se existir `origin/develop`, `git switch --track origin/develop`. |
| `git pull --ff-only` falha | Pare. Pode haver commits locais divergentes: não faça `reset` nem force. Peça orientação. |
| Fiz mudanças na branch errada | **Não faça push.** Pare, execute `git status` e peça ajuda para transferir as mudanças com segurança. |
| Meu PR mostra arquivos de outros colegas | Verifique a `base` e o histórico da sua branch. **Não faça merge** antes de entender o motivo. |
| O Git mostrou conflito no rebase | Resolva com cuidado ou use `git rebase --abort` e peça ajuda. |
| Meu push foi rejeitado depois do rebase | Em branch **exclusivamente sua**, confira o histórico e siga a orientação de `--force-with-lease` da seção 6. Nunca faça isso em `main` ou `develop`. |

---

## 11. Checklist rápido: todo novo trabalho

- [ ] Estou na pasta correta do projeto.
- [ ] Atualizei a `develop`: `git switch develop` + `git pull --ff-only origin develop`.
- [ ] Criei uma branch nova: `git switch -c feat/nome-da-tarefa`.
- [ ] Fiz **somente** as mudanças da minha tarefa.
- [ ] Conferi `git status` e `git diff`.
- [ ] Fiz `git add` dos arquivos corretos.
- [ ] Conferi `git diff --staged` e fiz `git commit`.
- [ ] Antes do PR, fiz `git fetch origin` e `git rebase origin/develop` na minha branch.
- [ ] Resolvi conflitos com cuidado e testei o funcionamento.
- [ ] Enviei a branch com `git push` (ou `git push -u origin ...` no primeiro envio); se houve rebase de commits já publicados, segui a orientação segura da seção 6.
- [ ] Abri PR com **base `develop`** e **compare minha `feat/...`**.
- [ ] Pedi revisão e esperei aprovação antes do merge.

**Regra de ouro:** `main` é a versão estável, `develop` reúne o que foi aprovado e cada tarefa nasce em uma branch separada. **Na dúvida, não force comandos: pergunte primeiro.**
