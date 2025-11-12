# app.py

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.messages import SystemMessage,HumanMessage,AIMessage
from dotenv import load_dotenv
from langchain_core.output_parsers import StrOutputParser


load_dotenv()  # Load environment variables from .env file if it exists

app = FastAPI()

# Add CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:8080", "http://127.0.0.1:8080"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


chat_histories = {}

conversation_key = "default-conversation"  # Default conversation key
    # Initialize chat history if it doesn't exist
if conversation_key not in chat_histories:
    system_message = SystemMessage(content="You are a AI assistant designed to help employees to understand the graph data.")
    chat_histories[conversation_key] = [system_message]
    


# LangChain Gemini LLM
llm = ChatGoogleGenerativeAI(model="gemini-2.0-flash", temperature=0.7)

class PromptRequest(BaseModel):
    prompt: str

@app.post("/generate")
async def generate_text(req: PromptRequest):
    chat_histories[conversation_key].append(HumanMessage(content=req.prompt))
    response = llm.invoke(chat_histories[conversation_key])
    parser = StrOutputParser()
    response = parser.parse(response.content)
    chat_histories[conversation_key].append(AIMessage(content=response))
    return {"response": response}

@app.get("/")
async def root():
    return {"message": "Server is running"}

@app.get("/health")
async def health_check():
    return {"status": "healthy", "service": "langchain-server"}
