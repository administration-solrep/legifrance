'Getting the tests path
Dim objArgs
Set objArgs = wscript.Arguments
testsDir = objArgs(0)

'Determining that the directory does exist
Dim objFSO
Set objFSO = CreateObject("Scripting.FileSystemObject")
DoesFolderExist = objFSO.FolderExists(testsDir)

If DoesFolderExist Then
    Dim qtApp 'Declare the Application object variable
    Dim qtTest 'Declare a Test object variable
  For Each objFolder In objFSO.GetFolder(testsDir).SubFolders
    WScript.Echo objFolder.Path
    Set qtApp = CreateObject("QuickTest.Application") 'Create the Application object
    qtApp.Launch 'Start QuickTest		qtApp.Visible = True 'Make the QuickTest application visible
    qtApp.Open objFolder.Path, False 'Open the test in read-only mode
    Set qtTest = qtApp.Test
    qtTest.Run 'Run the test
    qtTest.Close 'Close the test
    qtApp.Quit
  Next
Else
    'error
End If
