import fs from 'node:fs/promises';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {finalizePresentation} from '/Users/malesela/.codex/plugins/cache/openai-primary-runtime/presentations/26.1030.10813/skills/presentations/container_tools/artifact_tool_utils.mjs';
const skill='/Users/malesela/.codex/plugins/cache/openai-primary-runtime/presentations/26.1030.10813/skills/presentations';
const workspace='/Users/malesela/Capstone/Municipal-EM-System/docs/presentation';
const source='/Users/malesela/Capstone/Capstone presenation.pptx';
const result=await finalizePresentation({
 workspaceDir:workspace,candidatePath:path.join(workspace,'.build/candidate.pptx'),finalPath:path.join(workspace,'output/Capstone presentation - completed.pptx'),
 explicitTotalSlideCount:11,
 pythonExecutable:'/Users/malesela/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/bin/python3',
 integrityValidatorPath:path.join(skill,'container_tools/inspect_presentation_package_integrity.py'),layoutValidatorPath:path.join(skill,'container_tools/inspect_presentation_layout_geometry.py'),
 layoutArgs:['--expected-slide-size-emu','12192000,6858000','--validate-bullet-geometry','--validate-heading-fit'],
 requiredNativeTableOwnerSlides:[],requiredNativeChartOwnerSlides:[],
 fontPolicy:{basis:'reference',families:['Arial','Impact','Courier New'],referencePath:source,referenceSha256:createHash('sha256').update(await fs.readFile(source)).digest('hex')},
 verifyArtifactToolImport:true,receiptPath:path.join(workspace,'.build/validation.json')
});
console.log(JSON.stringify(result,null,2));
