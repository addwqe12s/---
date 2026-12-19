import tkinter as tk
from tkinter import ttk
import chess, chess.engine, threading, pathlib, sys
root=tk.Tk()
root.title("Chess Assistant PC — тренировка")
root.geometry("680x780")
root.configure(bg="#14251f")
board=chess.Board()
selected=None
busy=False
generation=0
human=chess.WHITE
glyph=dict(zip("KQRBNPkqrbnp","♔♕♖♗♘♙♚♛♜♝♞♟"))
status=tk.StringVar(value="Выбери фигуру")
canvas=tk.Canvas(root,width=560,height=560,highlightthickness=0)
canvas.pack(pady=12)
def draw():
    canvas.delete("all")
    for row in range(8):
        for col in range(8):
            sq=chess.square(col,7-row) if human else chess.square(7-col,row)
            x,y=col*70,row*70
            canvas.create_rectangle(x,y,x+70,y+70,fill="#e8e4cf" if (row+col)%2==0 else "#71965b",outline="")
            if sq==selected: canvas.create_rectangle(x+2,y+2,x+68,y+68,outline="#eab308",width=4)
            p=board.piece_at(sq)
            if p: canvas.create_text(x+35,y+35,text=glyph[p.symbol()],font=("Segoe UI Symbol",42),fill="#111111")
def calculate(play):
    global busy
    if busy or board.is_game_over(): return
    busy=True
    token=generation
    position=board.copy()
    status.set("Stockfish думает…")
    def work():
        try:
            base=pathlib.Path(getattr(sys,"_MEIPASS",pathlib.Path(__file__).parent))
            with chess.engine.SimpleEngine.popen_uci(str(base/"stockfish.exe"),timeout=10) as e:
                e.configure({"Threads":1,"Hash":32})
                result=e.analyse(position,chess.engine.Limit(time=.5))
                move=result["pv"][0]
                msg=position.san(move)+" | Оценка: "+str(result["score"].white())
            root.after(0,lambda:finish(token,move,msg,play))
        except Exception as exc:
            msg=str(exc)
            root.after(0,lambda:finish(token,None,msg,False))
    threading.Thread(target=work,daemon=True).start()
def finish(token,move,msg,play):
    global busy
    if token!=generation:return
    busy=False
    if play and move in board.legal_moves: board.push(move);draw()
    status.set(board.result() if board.is_game_over() else msg)
def click(event):
    global selected
    if busy or board.turn!=human or board.is_game_over():return
    col,row=event.x//70,event.y//70
    if not(0<=col<8 and 0<=row<8):return
    sq=chess.square(col,7-row) if human else chess.square(7-col,row)
    p=board.piece_at(sq)
    if p and p.color==human:selected=sq;draw();return
    if selected is None:return
    move=chess.Move(selected,sq)
    if move not in board.legal_moves:move=chess.Move(selected,sq,promotion=chess.QUEEN)
    if move in board.legal_moves:
        board.push(move);selected=None;draw();calculate(True)
    else:status.set("Недопустимый ход")
def reset(color):
    global board,human,selected,busy,generation
    generation+=1;busy=False;board=chess.Board();human=color;selected=None;draw();status.set("Новая партия")
    if not human:calculate(True)
canvas.bind("<Button-1>",click)
ttk.Label(root,textvariable=status,wraplength=620).pack(pady=8)
for label,action in [("Новая партия — белые",lambda:reset(True)),("Новая партия — чёрные",lambda:reset(False)),("Учебная подсказка",lambda:calculate(False))]:
    ttk.Button(root,text=label,command=action).pack(pady=4)
draw()
root.mainloop()
