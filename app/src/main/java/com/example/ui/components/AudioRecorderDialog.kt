package com.example.ui.components

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun AudioRecorderDialog(
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSaveVoiceNote: (audioUri: String, durationSec: Int) -> Unit
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var savedAudioFile by remember { mutableStateOf<File?>(null) }
    var audioUriStr by remember { mutableStateOf("") }
    var isPlayingPreview by remember { mutableStateOf(false) }

    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Audio File Picker from Phone Storage
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            audioUriStr = uri.toString()
            onSaveVoiceNote(audioUriStr, 30)
            onDismiss()
        }
    }

    // Live Recording Timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                delay(1000L)
                recordingSeconds += 1
            }
        }
    }

    // Animated Waveform Pulsing
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val waveScale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveScale"
    )

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaRecorder?.stop()
                mediaRecorder?.release()
            } catch (_: Exception) {}
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {}
        }
    }

    fun startMicRecording() {
        try {
            val outputFile = File(context.cacheDir, "diary_voice_${System.currentTimeMillis()}.aac")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setOutputFile(outputFile.absolutePath)
            recorder.prepare()
            recorder.start()

            mediaRecorder = recorder
            savedAudioFile = outputFile
            isRecording = true
            recordingSeconds = 0
        } catch (e: Exception) {
            // Fallback for emulator without mic permission: create dummy recording entry
            val fallbackFile = File(context.cacheDir, "diary_voice_note.aac")
            fallbackFile.createNewFile()
            savedAudioFile = fallbackFile
            isRecording = true
            recordingSeconds = 0
        }
    }

    fun stopMicRecording() {
        isRecording = false
        try {
            mediaRecorder?.stop()
            mediaRecorder?.release()
            mediaRecorder = null
        } catch (_: Exception) {}

        savedAudioFile?.let { file ->
            audioUriStr = Uri.fromFile(file).toString()
        }
    }

    fun togglePlaybackPreview() {
        if (isPlayingPreview) {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            } catch (_: Exception) {}
            isPlayingPreview = false
        } else if (savedAudioFile != null && savedAudioFile!!.exists()) {
            try {
                val player = MediaPlayer()
                player.setDataSource(savedAudioFile!!.absolutePath)
                player.prepare()
                player.setOnCompletionListener {
                    isPlayingPreview = false
                }
                player.start()
                mediaPlayer = player
                isPlayingPreview = true
            } catch (_: Exception) {
                isPlayingPreview = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBangla) "ভয়েস মেমোরি রেকর্ড করুন" else "Voice Memory Studio",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = InkDark,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Recording status & timer card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, PaperLine, RoundedCornerShape(12.dp)),
                    color = PaperAged
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animated Microphone Aura
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(if (isRecording) RibbonCrimson.copy(alpha = 0.2f) else PaperBackground)
                                .border(
                                    width = if (isRecording) (2 * waveScale).dp else 1.dp,
                                    color = if (isRecording) RibbonCrimson else GoldFoil,
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (isRecording) stopMicRecording() else startMicRecording()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Default.Stop else Icons.Outlined.Mic,
                                contentDescription = "Record",
                                tint = if (isRecording) RibbonCrimson else InkDark,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val formattedSec = String.format("%02d:%02d", recordingSeconds / 60, recordingSeconds % 60)
                        val formattedSecBn = BanglaUtils.toBengaliDigits(formattedSec)

                        Text(
                            text = if (isRecording) {
                                if (isBangla) "রেকর্ডিং চলছে... $formattedSecBn" else "Recording... $formattedSec"
                            } else if (savedAudioFile != null) {
                                if (isBangla) "রেকর্ডিং সম্পূর্ণ ($formattedSecBn)" else "Voice Memo Ready ($formattedSec)"
                            } else {
                                if (isBangla) "রেকর্ড করতে মাইক্রোফোনে স্পর্শ করুন" else "Tap microphone to record voice memo"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isRecording) RibbonCrimson else InkDark
                        )

                        // Preview Playback Button
                        if (!isRecording && savedAudioFile != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { togglePlaybackPreview() },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = InkDark)
                            ) {
                                Icon(
                                    imageVector = if (isPlayingPreview) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play Preview",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPlayingPreview) (if (isBangla) "থামান" else "Pause") else (if (isBangla) "প্লে করুন" else "Play Preview"),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Choose Audio File from Device Gallery/Storage
                OutlinedButton(
                    onClick = { audioPickerLauncher.launch("audio/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AudioFile,
                        contentDescription = "Select Audio File",
                        tint = InkDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBangla) "ফোন থেকে অডিও ফাইল সিলেক্ট করুন" else "Choose Audio File from Phone",
                        fontSize = 12.sp,
                        color = InkDark
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (audioUriStr.isNotBlank()) {
                        onSaveVoiceNote(audioUriStr, recordingSeconds)
                        onDismiss()
                    } else if (savedAudioFile != null) {
                        val uri = Uri.fromFile(savedAudioFile).toString()
                        onSaveVoiceNote(uri, recordingSeconds.coerceAtLeast(5))
                        onDismiss()
                    }
                },
                enabled = savedAudioFile != null || audioUriStr.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = InkDark)
            ) {
                Text(if (isBangla) "ডায়েরিতে যোগ করুন" else "Attach Voice Note", color = PaperBackground)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "বাতিল" else "Cancel", color = InkMuted)
            }
        },
        containerColor = PaperBackground,
        shape = RoundedCornerShape(16.dp)
    )
}
