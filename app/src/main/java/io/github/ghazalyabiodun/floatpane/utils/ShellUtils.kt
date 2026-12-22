package io.github.ghazalyabiodun.floatpane.utils

import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.IOException
import java.io.InputStreamReader

/**
 * Shell command runner. Runs through the Shizuku user service under the shell uid.
 */
class ShellUtils private constructor() {

    class CommandResult(
        var result: Int,
        var successMsg: String?,
        var errorMsg: String?
    )

    companion object {
        private const val COMMAND_SH = "sh"
        private const val COMMAND_EXIT = "exit\n"
        private const val COMMAND_LINE_END = "\n"

        fun execCommand(command: String): CommandResult {
            return execCommand(arrayOf(command))
        }

        private fun execCommand(commands: Array<String>?): CommandResult {
            var result = -1
            if (commands == null || commands.isEmpty()) {
                return CommandResult(result, null, null)
            }
            var process: Process? = null
            var successResult: BufferedReader? = null
            var errorResult: BufferedReader? = null
            var successMsg: StringBuilder? = null
            var errorMsg: StringBuilder? = null
            var os: DataOutputStream? = null
            try {
                process = Runtime.getRuntime().exec(COMMAND_SH)
                os = DataOutputStream(process.outputStream)
                for (command in commands) {
                    os.write(command.toByteArray())
                    os.writeBytes(COMMAND_LINE_END)
                    os.flush()
                }
                os.writeBytes(COMMAND_EXIT)
                os.flush()
                result = process.waitFor()
                successMsg = StringBuilder()
                errorMsg = StringBuilder()
                successResult = BufferedReader(
                    InputStreamReader(process.inputStream)
                )
                errorResult = BufferedReader(
                    InputStreamReader(process.errorStream)
                )
                var s: String?
                while (successResult.readLine().also { s = it } != null) {
                    successMsg.append(s)
                }
                while (errorResult.readLine().also { s = it } != null) {
                    errorMsg.append(s)
                }
            } catch (e: Exception) {
            } finally {
                try {
                    os?.close()
                    successResult?.close()
                    errorResult?.close()
                } catch (e: IOException) {
                }
                process?.destroy()
            }
            return CommandResult(result, successMsg?.toString(), errorMsg?.toString())
        }
    }
}
