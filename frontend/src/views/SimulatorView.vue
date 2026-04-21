<script setup>
import { ref } from 'vue'
import { Loader2, RotateCcw, Trophy, Frown, Minus } from 'lucide-vue-next'
import axios from 'axios'

// 0=石头, 1=剪刀, 2=布
const choices = [
  { id: 0, name: '石头', image: '/images/rock.png' },
  { id: 1, name: '剪刀', image: '/images/scissors.png' },
  { id: 2, name: '布', image: '/images/paper.png' }
]

const playerChoice = ref(null)
const aiChoice = ref(null)
const result = ref(null) // 'win' | 'lose' | 'draw'
const isPlaying = ref(false)
const score = ref({ wins: 0, losses: 0, draws: 0 })
const showResult = ref(false)

const judge = (player, ai) => {
  if (player === ai) return 'draw'
  // 石头(0)赢剪刀(1)，剪刀(1)赢布(2)，布(2)赢石头(0)
  if ((player === 0 && ai === 1) || (player === 1 && ai === 2) || (player === 2 && ai === 0)) {
    return 'win'
  }
  return 'lose'
}

const play = async (choiceId) => {
  if (isPlaying.value) return
  
  playerChoice.value = choiceId
  aiChoice.value = null
  result.value = null
  showResult.value = false
  isPlaying.value = true

  try {
    const response = await axios.get('/api/ai/stone_chat', {
      params: { prompt: `我出了${choiceId}`}
    })

    // 从后端返回的内容中提取数字 0/1/2
    const text = String(response.data?.reply || response.data || '')
    const match = text.match(/[012]/)
    const aiNum = match ? parseInt(match[0]) : Math.floor(Math.random() * 3)

    aiChoice.value = aiNum
    result.value = judge(choiceId, aiNum)

    if (result.value === 'win') score.value.wins++
    else if (result.value === 'lose') score.value.losses++
    else score.value.draws++

    showResult.value = true
  } catch (error) {
    console.error('Request failed:', error)
    // 后端未连接时用随机数模拟
    const aiNum = Math.floor(Math.random() * 3)
    aiChoice.value = aiNum
    result.value = judge(choiceId, aiNum)

    if (result.value === 'win') score.value.wins++
    else if (result.value === 'lose') score.value.losses++
    else score.value.draws++

    showResult.value = true
  }

  isPlaying.value = false
}

const resetGame = () => {
  playerChoice.value = null
  aiChoice.value = null
  result.value = null
  showResult.value = false
  score.value = { wins: 0, losses: 0, draws: 0 }
}

const resultText = {
  win: '🎉 你赢了！',
  lose: '😔 你输了！',
  draw: '🤝 平局！'
}

const resultClass = {
  win: 'result-win',
  lose: 'result-lose',
  draw: 'result-draw'
}
</script>

<template>
  <div class="game-container">
    <!-- Header -->
    <header class="game-header glass">
      <div>
        <h2>✊✌️✋ 石头剪刀布</h2>
        <p>选择你的手势，挑战 AI！</p>
      </div>
      <button class="reset-btn glass" @click="resetGame">
        <RotateCcw :size="16" /> 重置比分
      </button>
    </header>

    <!-- Scoreboard -->
    <div class="scoreboard">
      <div class="score-card glass win-card">
        <Trophy :size="20" class="score-icon win-icon" />
        <span class="score-label">胜利</span>
        <span class="score-value">{{ score.wins }}</span>
      </div>
      <div class="score-card glass draw-card">
        <Minus :size="20" class="score-icon draw-icon" />
        <span class="score-label">平局</span>
        <span class="score-value">{{ score.draws }}</span>
      </div>
      <div class="score-card glass lose-card">
        <Frown :size="20" class="score-icon lose-icon" />
        <span class="score-label">失败</span>
        <span class="score-value">{{ score.losses }}</span>
      </div>
    </div>

    <!-- Battle Arena -->
    <div class="arena">
      <!-- Player Side -->
      <div class="player-side">
        <h3>你的出拳</h3>
        <div class="choice-display glass">
          <img v-if="playerChoice !== null" :src="choices[playerChoice].image" :alt="choices[playerChoice].name" class="choice-img" />
          <span v-else class="placeholder">❓</span>
        </div>
        <span v-if="playerChoice !== null" class="choice-name">{{ choices[playerChoice].name }}</span>
      </div>

      <!-- VS Badge -->
      <div class="vs-badge">
        <Loader2 v-if="isPlaying" :size="24" class="spinner" />
        <span v-else-if="showResult" :class="resultClass[result]" class="result-badge">
          {{ resultText[result] }}
        </span>
        <span v-else class="vs-text">VS</span>
      </div>

      <!-- AI Side -->
      <div class="player-side">
        <h3>AI 出拳</h3>
        <div class="choice-display glass">
          <img v-if="aiChoice !== null" :src="choices[aiChoice].image" :alt="choices[aiChoice].name" class="choice-img" />
          <Loader2 v-else-if="isPlaying" :size="32" class="spinner placeholder-spinner" />
          <span v-else class="placeholder">🤖</span>
        </div>
        <span v-if="aiChoice !== null" class="choice-name">{{ choices[aiChoice].name }}</span>
      </div>
    </div>

    <!-- Choice Buttons -->
    <div class="choices-section">
      <p class="prompt-text">选择你的手势开始对决：</p>
      <div class="choices-row">
        <button 
          v-for="choice in choices" 
          :key="choice.id"
          class="choice-btn glass"
          :class="{ selected: playerChoice === choice.id, disabled: isPlaying }"
          :disabled="isPlaying"
          @click="play(choice.id)"
        >
          <img :src="choice.image" :alt="choice.name" class="btn-img" />
          <span>{{ choice.name }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.game-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  width: 100%;
  padding: 24px 32px;
  overflow-y: auto;
  gap: 24px;
  background: var(--bg-color);
}

.game-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-radius: 16px;
  background: var(--surface-color);
  border: 1px solid var(--border-color);
}

.game-header h2 {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0 0 4px 0;
  color: var(--text-primary);
}

.game-header p {
  color: var(--text-secondary);
  margin: 0;
  font-size: 0.95rem;
}

.reset-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  border: 1px solid var(--border-color);
  background: var(--surface-color);
  color: var(--text-primary);
  border-radius: 10px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s;
}
.reset-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

/* Scoreboard */
.scoreboard {
  display: flex;
  gap: 16px;
}

.score-card {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 12px;
  background: var(--surface-color);
  border: 1px solid var(--border-color);
}

.score-icon { flex-shrink: 0; }
.win-icon { color: #10b981; }
.draw-icon { color: #f59e0b; }
.lose-icon { color: #ef4444; }

.score-label {
  font-size: 0.9rem;
  color: var(--text-secondary);
  flex: 1;
}

.score-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: var(--text-primary);
}

/* Arena */
.arena {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  padding: 32px 0;
}

.player-side {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.player-side h3 {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-secondary);
  margin: 0;
}

.choice-display {
  width: 160px;
  height: 160px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--surface-color);
  border: 2px solid var(--border-color);
  transition: all 0.3s ease;
  overflow: hidden;
}

.choice-img {
  width: 120px;
  height: 120px;
  object-fit: contain;
  animation: popIn 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes popIn {
  0% { transform: scale(0.3); opacity: 0; }
  100% { transform: scale(1); opacity: 1; }
}

.placeholder {
  font-size: 3rem;
  opacity: 0.4;
}

.choice-name {
  font-size: 1rem;
  font-weight: 600;
  color: var(--text-primary);
}

.vs-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 120px;
}

.vs-text {
  font-size: 1.5rem;
  font-weight: 800;
  color: var(--border-color);
  letter-spacing: 4px;
}

.result-badge {
  font-size: 1.2rem;
  font-weight: 700;
  padding: 8px 16px;
  border-radius: 12px;
  animation: popIn 0.4s ease;
  white-space: nowrap;
}

.result-win {
  color: #10b981;
  background: rgba(16, 185, 129, 0.1);
}

.result-lose {
  color: #ef4444;
  background: rgba(239, 68, 68, 0.1);
}

.result-draw {
  color: #f59e0b;
  background: rgba(245, 158, 11, 0.1);
}

/* Choice Buttons */
.choices-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding-top: 8px;
}

.prompt-text {
  color: var(--text-secondary);
  font-size: 1rem;
  margin: 0;
}

.choices-row {
  display: flex;
  gap: 20px;
}

.choice-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 28px;
  border-radius: 16px;
  border: 2px solid var(--border-color);
  background: var(--surface-color);
  cursor: pointer;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  color: var(--text-primary);
  font-weight: 600;
  font-size: 0.95rem;
}

.choice-btn:hover:not(:disabled) {
  border-color: var(--primary-color);
  transform: translateY(-6px);
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.25);
}

.choice-btn.selected {
  border-color: var(--primary-color);
  background: rgba(99, 102, 241, 0.08);
}

.choice-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-img {
  width: 72px;
  height: 72px;
  object-fit: contain;
}

.spinner {
  animation: spin 1s linear infinite;
  color: var(--primary-color);
}

.placeholder-spinner {
  opacity: 0.5;
}

@keyframes spin {
  100% { transform: rotate(360deg); }
}
</style>
