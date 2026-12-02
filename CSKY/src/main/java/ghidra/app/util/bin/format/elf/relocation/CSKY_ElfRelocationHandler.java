package ghidra.app.util.bin.format.elf.relocation;

import ghidra.app.util.bin.format.elf.*;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Program;
import ghidra.program.model.mem.Memory;
import ghidra.program.model.mem.MemoryAccessException;
import ghidra.program.model.reloc.Relocation.Status;
import ghidra.program.model.reloc.RelocationResult;
import ghidra.sleigh.grammar.SleighParser_SemanticParser.return_stmt_return;
import ghidra.util.exception.NotFoundException;

public class CSKY_ElfRelocationHandler extends ElfRelocationHandler {
	private static final int EF_CSKY_ABIMASK = 0xf0000000;
	private static final int EF_CSKY_ABIV2 = 0x20000000;

	@Override
	public boolean canRelocate(ElfHeader elf) {
		return elf.e_machine() == 39 ||
			(elf.e_machine() == ElfConstants.EM_CSKY &&
				(elf.e_flags() & EF_CSKY_ABIMASK) == EF_CSKY_ABIV2);
	}

	@Override
	public RelocationResult relocate(ElfRelocationContext elfRelocationContext, ElfRelocation relocation,
			Address relocationAddress) throws MemoryAccessException, NotFoundException {
		ElfHeader elf = elfRelocationContext.getElfHeader();
		if (!canRelocate(elf)) {
			return RelocationResult.FAILURE;
		}

		Program program = elfRelocationContext.getProgram();
		Memory memory = program.getMemory();

		int type = relocation.getType();
		if (CSKY_ElfRelocationConstants.R_CSKY_NONE == type) {
			return RelocationResult.SKIPPED;
		}

		long addend = relocation.hasAddend() ? relocation.getAddend() : memory.getInt(relocationAddress);
		long offset = relocationAddress.getOffset();
		long base = elfRelocationContext.getImageBaseWordAdjustmentOffset();

		ElfSymbol sym = null;
		long symbolValue = 0;
		Address symbolAddr = null;
		String symbolName = null;

		int symbolIndex = relocation.getSymbolIndex();
		if (symbolIndex != 0) {
			sym = elfRelocationContext.getSymbol(symbolIndex);
		}

		if (sym != null) {
			symbolAddr = elfRelocationContext.getSymbolAddress(sym);
			symbolValue = elfRelocationContext.getSymbolValue(sym);
			symbolName = sym.getNameAsString();
		}

		int value32;
		int byteLength = 0;

		switch (type) {
		case CSKY_ElfRelocationConstants.R_CSKY_32:
			value32 = (int) (symbolValue + addend);
			byteLength = 4;
			memory.setInt(relocationAddress, value32);
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_PC32:
			value32 = (int) (symbolValue + addend) - (int) offset;
			byteLength = 4;
			memory.setInt(relocationAddress, value32);
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_RELATIVE:
			value32 = (int) (base + addend);
			byteLength = 4;
			memory.setInt(relocationAddress, value32);
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_GLOB_DAT:
			value32 = (int) (symbolValue + addend);
			byteLength = 4;
			memory.setInt(relocationAddress, value32);
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_JUMP_SLOT:
			value32 = (int) (symbolValue);
			byteLength = 4;
			memory.setInt(relocationAddress, value32);
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_PCRELJSR_IMM11BY2:
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_PCRELJSR_IMM26BY2:
			// Only CK810 will handle this, ignore now
			markAsWarning(program, relocationAddress, "R_CSKY_PCRELJSR_IMM26BY2", symbolName, symbolIndex,
					"TODO, only for CK810", elfRelocationContext.getLog());
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_ADDR_HI16:
			markAsWarning(program, relocationAddress, "R_CSKY_ADDR_HI16", symbolName, symbolIndex, "TODO",
					elfRelocationContext.getLog());
			break;
		case CSKY_ElfRelocationConstants.R_CSKY_ADDR_LO16:
			markAsWarning(program, relocationAddress, "R_CSKY_ADDR_LO16", symbolName, symbolIndex, "TODO",
					elfRelocationContext.getLog());
			break;
		default:
			markAsUnhandled(program, relocationAddress, type, symbolIndex, symbolName, elfRelocationContext.getLog());
			break;
		}
		if (byteLength > 0) {
			return new RelocationResult(Status.APPLIED, byteLength);
		}

		return RelocationResult.UNSUPPORTED;
	}
}
